package com.kaveks.resumeservice.controller;

import com.kaveks.commonlib.domain.user.UserRole;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping("/resume")
    public String home(){
        return "Service for managing user resume " + UserRole.ROLE_JOB_SEEKER;
    }
}
