package com.kaveks.applicationservice.controller;

import com.kaveks.commonlib.domain.user.UserRole;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping("/preferences")
    public String home(){
        return "Service for user preferences " + UserRole.ROLE_JOB_SEEKER;
    }
}
