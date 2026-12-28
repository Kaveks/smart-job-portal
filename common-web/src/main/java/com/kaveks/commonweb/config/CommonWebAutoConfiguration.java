
package com.kaveks.commonweb.config;

import com.kaveks.commonweb.exception.DownstreamServiceExceptionHandler;
import com.kaveks.commonweb.exception.GlobalExceptionHandler;
import com.kaveks.commonweb.http.RestClientConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import({
        GlobalExceptionHandler.class,
        DownstreamServiceExceptionHandler.class,
        RestClientConfiguration.class,
})
public class CommonWebAutoConfiguration {

}
