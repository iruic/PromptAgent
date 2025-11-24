package com.example.ai;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@Controller
@RestController
public class HelloController {
    //专门接收"/hello"请求
    @RequestMapping("/ai")
    public String hello() {
        return "It's Cool!";
    }
}