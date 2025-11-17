package com.instrument.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;

@Controller
public class ArtistController {

    @GetMapping("/saxophone_artists")
    public String saxophoneArtists(Model model) {
        // 控制模块显示
        model.addAttribute("showFeaturedArtist", true);
        model.addAttribute("showAlbumSection", true);
        model.addAttribute("showTimeline", true);
        
        // 图片文本数据
        model.addAttribute("heroImageUrl", "https://picsum.photos/id/1076/1920/1080");
        model.addAttribute("heroTitle", "世界顶级萨克斯艺术家");
        model.addAttribute("heroSubtitle", "探索才华横溢的萨克斯演奏家们的音乐世界");
        
        return "saxophone_artists";
    }
}