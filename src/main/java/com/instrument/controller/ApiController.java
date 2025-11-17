package com.instrument.controller;

import com.instrument.entity.Product;
import com.instrument.entity.User;
import com.instrument.service.ProductService;
import com.instrument.service.impl.UserServiceImpl;
import com.instrument.util.ProductConverter;
import com.instrument.vo.ProductDetailVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // 允许跨域访问
public class ApiController {

    private final ProductService productService;
    private final UserServiceImpl userService;
    private final AuthenticationManager authenticationManager;
    private final ProductConverter productConverter;

    public ApiController(ProductService productService, UserServiceImpl userService, 
                        AuthenticationManager authenticationManager, ProductConverter productConverter) {
        this.productService = productService;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.productConverter = productConverter;
    }

    // 登录API
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证用户凭据
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );
            
            // 设置认证信息
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("username", username);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("登录失败: " + e.getMessage());
            e.printStackTrace();
            
            response.put("success", false);
            response.put("message", "用户名或密码错误");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 获取产品列表
    @GetMapping("/products")
    public ResponseEntity<Map<String, Object>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.getAllProducts(pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("products", products.getContent());
        response.put("currentPage", products.getNumber());
        response.put("totalPages", products.getTotalPages());
        response.put("totalItems", products.getTotalElements());
        
        return ResponseEntity.ok(response);
    }

    // 获取单个产品详情
    @GetMapping("/products/{id}")
    public ResponseEntity<ProductDetailVO> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        // 将Product对象转换为ProductDetailVO对象，处理图片和规格数据
        ProductDetailVO productDetailVO = productConverter.convertToProductDetailVO(product);
        return ResponseEntity.ok(productDetailVO);
    }

    // 创建产品
    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product savedProduct = productService.saveProduct(product);
        return ResponseEntity.ok(savedProduct);
    }

    // 更新产品
    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        Product updatedProduct = productService.saveProduct(product);
        return ResponseEntity.ok(updatedProduct);
    }

    // 删除产品
    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

    // 获取首页数据
    @GetMapping("/home")
    public ResponseEntity<Map<String, Object>> getHomeData() {
        Pageable pageable = PageRequest.of(0, 6);
        List<Product> featuredProducts = productService.getAllProducts(pageable).getContent();
        
        Map<String, Object> response = new HashMap<>();
        response.put("featuredProducts", featuredProducts);
        response.put("totalProducts", productService.getAllProducts().size());
        
        return ResponseEntity.ok(response);
    }

    // 获取统计数据（管理后台用）
    @GetMapping("/admin/stats")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productService.getAllProducts().size());
        stats.put("totalOrders", 0); // TODO: 实现订单服务
        stats.put("totalUsers", 0);  // TODO: 实现用户服务
        stats.put("totalRevenue", 0.0); // TODO: 实现收入统计
        
        return ResponseEntity.ok(stats);
    }


}