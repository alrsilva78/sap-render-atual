package com.sap.sap.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/home", "/home/**"})
    public String forward() {
        return "forward:/index.html";
    }
}