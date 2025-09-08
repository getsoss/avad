package com.study.study;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.view.RedirectView;


@Controller
public class MainController {
    @GetMapping("/sbb")
    @ResponseBody
    public String index() {
        return "indexㅇㅇㅁㄴㅇ";
    }

    @GetMapping("/")
    public RedirectView root() {
        return new RedirectView("/post/list");
    }
}
