package com.instrument.controller;

import com.instrument.entity.ContactMessage;
import com.instrument.service.ContactMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ContactController {
    private final ContactMessageService contactMessageService;

    /**
     * 显示联系表单页面
     */
    @GetMapping("/contact")
    public String showContactForm(Model model) {
        model.addAttribute("contactMessage", new ContactMessage());
        return "contact";
    }

    /**
     * 处理联系表单提交
     */
    @PostMapping("/contact")
    public String submitContactForm(@Valid @ModelAttribute ContactMessage contactMessage,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "contact";
        }

        try {
            contactMessage.setCreatedAt(LocalDateTime.now());
            contactMessage.setProcessed(false);
            contactMessageService.saveMessage(contactMessage);
            redirectAttributes.addFlashAttribute("successMessage", "您的留言已成功提交，我们会尽快回复您！");
            return "redirect:/contact";
        } catch (Exception e) {
            bindingResult.rejectValue("", null, "提交失败，请稍后重试：" + e.getMessage());
            return "contact";
        }
    }
}