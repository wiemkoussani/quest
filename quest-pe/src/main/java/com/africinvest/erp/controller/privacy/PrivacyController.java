package com.africinvest.app;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class PrivacyController {

    @GetMapping("/privacy.html")
    public ModelAndView servePrivacyPage() {
        return new ModelAndView("privacy");
    }
}
