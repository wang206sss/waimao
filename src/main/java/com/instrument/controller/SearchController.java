package com.instrument.controller;

import com.instrument.entity.Product;
import com.instrument.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class SearchController {

    private final ProductRepository productRepository;

    @Autowired
    public SearchController(ProductRepository productRepository) {
          this.productRepository = productRepository;
      }

    

    @GetMapping("/search")
    public String search(@RequestParam String query, Model model) {
        // 全字符匹配，不区分大小写
        List<Product> products = productRepository.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());

        model.addAttribute("query", query);
        model.addAttribute("products", products);

        return "search";    }
}