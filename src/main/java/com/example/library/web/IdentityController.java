package com.example.library.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.model.GetCallerIdentityResponse;

import java.util.Map;

@RestController
public class IdentityController {

    private final StsClient sts;

    public IdentityController(StsClient sts) {
        this.sts = sts;
    }

    @GetMapping("/api/aws/identity")
    public Map<String, String> identity() {
        GetCallerIdentityResponse r = sts.getCallerIdentity();
        return Map.of("account", r.account(), "arn", r.arn());
    }
}