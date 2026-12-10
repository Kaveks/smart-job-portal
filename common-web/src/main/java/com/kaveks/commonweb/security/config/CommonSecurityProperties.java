
package com.kaveks.commonweb.security.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@ConfigurationProperties(prefix = "app.security")
public class CommonSecurityProperties {

    private List<String> publicEndpoints = new ArrayList<>();

}
