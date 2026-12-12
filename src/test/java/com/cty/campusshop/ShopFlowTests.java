// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop;

import com.cty.campusshop.dto.SessionUser;
import com.cty.campusshop.entity.*;
import com.cty.campusshop.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ShopFlowTests {

    @Autowired private AuthService authService;
    @Autowired private ProductService productService;
    @Autowired private CartService cartService;
    @Autowired private OrderService orderService;
    @Autowired private StatsService statsService;
    @Autowired private MockMvc mockMvc;
    @MockitoBean private MailService mailService;

    @Test
    void completeShoppingFlow() throws Exception {
        User user = authService.register("buyer", "buyer@example.com", "abc123", "abc123");
        Product product = productService.search("", "").get(0);
        int oldStock = product.getStock();

        cartService.add(user, product.getId(), 2);
        assertEquals(0, cartService.total(user).compareTo(product.getPrice().multiply(BigDecimal.valueOf(2))));
        mockMvc.perform(get("/cart").sessionAttr("loginUser",
                        new SessionUser(user.getId(), user.getUsername(), user.getRole())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        product.getPrice().multiply(BigDecimal.valueOf(2)).toPlainString())));

        ShopOrder order = orderService.checkout(user, "陈同学", "13800138000", "广州市天河区五山路 1 号");
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(oldStock - 2, product.getStock());
        assertTrue(cartService.items(user).isEmpty());

        orderService.pay(user, order.getId());
        orderService.ship(order.getId());
        orderService.confirm(user, order.getId());
        assertEquals(OrderStatus.COMPLETED, orderService.ownedOrder(user, order.getId()).getStatus());
        assertEquals(1, statsService.buildStats().orderCount());
    }

    @Test
    void cancellingOrderRestoresStock() {
        User user = authService.register("cancelUser", "cancel@example.com", "abc123", "abc123");
        Product product = productService.search("", "").get(0);
        int oldStock = product.getStock();
        cartService.add(user, product.getId(), 1);
        ShopOrder order = orderService.checkout(user, "陈同学", "13800138000", "广州市天河区五山路 1 号");

        orderService.cancelOwn(user, order.getId());

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(oldStock, product.getStock());
    }

    @Test
    void duplicateUsernameIsRejected() {
        authService.register("sameName", "one@example.com", "abc123", "abc123");
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> authService.register("sameName", "two@example.com", "abc123", "abc123"));
        assertEquals("用户名已存在", error.getMessage());
    }

    @Test
    void publicPagesAndAccessRulesWork() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("共 6 件")))
                .andExpect(content().string(not(containsString("管理后台"))));
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
        mockMvc.perform(get("/cart")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/admin/products")
                        .sessionAttr("loginUser", new SessionUser(999L, "customer", Role.CUSTOMER)))
                .andExpect(status().isForbidden());
    }
}
