package com.instrument.controller;

import com.instrument.entity.Product;
import com.instrument.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;
    
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // 产品列表页面
    @GetMapping
    public String productList(Model model, 
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "12") int size,
                           @RequestParam(required = false) String category) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products;
        
        if (category != null && !category.isEmpty()) {
            // TODO: 实现按分类筛选已发布产品
            products = productService.getPublishedProducts(pageable);
        } else {
            products = productService.getPublishedProducts(pageable);
        }
        
        model.addAttribute("products", products.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", products.getTotalPages());
        model.addAttribute("totalItems", products.getTotalElements());
        model.addAttribute("selectedCategory", category);
        
        return "products";
    }

    // 产品详情页面
    @GetMapping("/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        if (product == null || !"published".equals(product.getStatus())) {
            return "redirect:/products";
        }
        model.addAttribute("product", product);
        return "saxophone-product";
    }

    // API接口 - 获取所有已发布产品（分页）
    @GetMapping("/api")
    @ResponseBody
    public Page<Product> getAllProductsApi(Pageable pageable) {
        return productService.getPublishedProducts(pageable);
    }

    // API接口 - 获取单个已发布产品详情
    @GetMapping("/api/{id}")
    @ResponseBody
    public Product getProductDetailApi(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product != null && "published".equals(product.getStatus())) {
            return product;
        }
        return null;
    }

    // API接口 - 新增产品
    @PostMapping("/api")
    @ResponseBody
    public Product saveProductApi(@Valid @RequestBody Product product) {
        return productService.saveProduct(product);
    }

    // API接口 - 删除产品
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public void deleteProductApi(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    // API接口 - 更新产品
    @PutMapping("/api/{id}")
    @ResponseBody
    public Product updateProductApi(@PathVariable Long id, @Valid @RequestBody Product product) {
        product.setId(id);
        return productService.saveProduct(product);
    }
}