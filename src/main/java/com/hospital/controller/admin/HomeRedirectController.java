package com.hospital.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 根路径访问重定向到 API 文档，避免出现 Whitelabel 404。
 */
@Controller
public class HomeRedirectController {

    /** 根路径重定向到接口文档页。 */
    @GetMapping("/")
    public String index() {
        return "redirect:/doc.html";
    }

    /** 兼容错误 Swagger 路径拼写并重定向。 */
    @GetMapping("/swagger-ui/index.htmld")
    public String swaggerTypoAlias() {
        return "redirect:/doc.html";
    }
}
