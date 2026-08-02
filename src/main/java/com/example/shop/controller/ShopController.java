package com.example.shop.controller;

import com.example.shop.form.OrderForm;
import com.example.shop.model.Order;
import com.example.shop.model.OrderStatus;
import com.example.shop.model.Product;
import com.example.shop.service.BusinessException;
import com.example.shop.service.ShopService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    /** 商品列表 */
    @GetMapping({"/", "/products"})
    public String listProducts(Model model) {
        model.addAttribute("products", shopService.listProducts());
        return "products";
    }

    /** 商品详情 */
    @GetMapping("/product/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", shopService.findProduct(id));
        return "product";
    }

    /** 确认订单：展示商品与数量，填写收货信息 */
    @GetMapping("/order/confirm")
    public String confirmOrder(@RequestParam Long productId,
                               @RequestParam(defaultValue = "1") int quantity,
                               Model model) {
        Product product = shopService.findProduct(productId);
        if (quantity < 1) {
            quantity = 1;
        }
        if (quantity > product.getStock()) {
            throw new BusinessException("购买数量超过库存（当前库存 " + product.getStock() + " 件）");
        }

        OrderForm form = new OrderForm();
        form.setProductId(productId);
        form.setQuantity(quantity);

        model.addAttribute("product", product);
        model.addAttribute("quantity", quantity);
        model.addAttribute("total", product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        model.addAttribute("form", form);
        return "order-confirm";
    }

    /** 提交订单 */
    @PostMapping("/order")
    public String createOrder(@Valid @ModelAttribute("form") OrderForm form,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            Product product = shopService.findProduct(form.getProductId());
            int quantity = form.getQuantity() == null ? 1 : form.getQuantity();
            model.addAttribute("product", product);
            model.addAttribute("quantity", quantity);
            model.addAttribute("total", product.getPrice().multiply(BigDecimal.valueOf(quantity)));
            return "order-confirm";
        }
        Order order = shopService.createOrder(form.getProductId(), form.getQuantity(),
                form.getReceiverName(), form.getReceiverPhone(), form.getReceiverAddress());
        return "redirect:/order/" + order.getOrderNo();
    }

    /** 订单详情 */
    @GetMapping("/order/{orderNo}")
    public String viewOrder(@PathVariable String orderNo, Model model) {
        model.addAttribute("order", shopService.findOrderByOrderNo(orderNo));
        return "order";
    }

    /** 订单列表 */
    @GetMapping("/orders")
    public String listOrders(Model model) {
        model.addAttribute("orders", shopService.listOrders());
        return "orders";
    }

    /** 模拟支付页 */
    @GetMapping("/order/{orderNo}/pay")
    public String payPage(@PathVariable String orderNo, Model model) {
        Order order = shopService.findOrderByOrderNo(orderNo);
        if (order.getStatus() == OrderStatus.PAID) {
            return "redirect:/order/" + orderNo + "/pay/success";
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("订单已取消，无法支付");
        }
        model.addAttribute("order", order);
        return "pay";
    }

    /** 执行模拟支付（支付宝/微信走扫码，银行卡携带银行与卡号） */
    @PostMapping("/order/{orderNo}/pay")
    public String pay(@PathVariable String orderNo,
                      @RequestParam(required = false) String payMethod,
                      @RequestParam(required = false) String payBank,
                      @RequestParam(required = false) String payCardNo,
                      RedirectAttributes redirectAttributes) {
        shopService.payOrder(orderNo, payMethod == null || payMethod.isBlank() ? "支付宝" : payMethod,
                payBank, payCardNo);
        redirectAttributes.addFlashAttribute("paid", true);
        return "redirect:/order/" + orderNo + "/pay/success";
    }

    /** 支付成功页 */
    @GetMapping("/order/{orderNo}/pay/success")
    public String paySuccess(@PathVariable String orderNo, Model model) {
        model.addAttribute("order", shopService.findOrderByOrderNo(orderNo));
        return "pay-success";
    }

    /** 取消订单 */
    @PostMapping("/order/{orderNo}/cancel")
    public String cancelOrder(@PathVariable String orderNo, RedirectAttributes redirectAttributes) {
        shopService.cancelOrder(orderNo);
        redirectAttributes.addFlashAttribute("msg", "订单已取消，库存已恢复");
        return "redirect:/orders";
    }
}
