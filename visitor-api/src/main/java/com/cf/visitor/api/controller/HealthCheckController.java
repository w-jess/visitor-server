package com.cf.visitor.api.controller;


import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/ops")
@Api(tags = "健康检查")
public class HealthCheckController {

    /**
     * 存活检查
     *
     * @return
     */
    @GetMapping("/heart")
    public String aliveCheck() {
//        log.info("<--------aliveCheck------->");
        return "200";
    }

    /**
     * 就绪检查
     *
     * @return
     */
    @GetMapping("/ready")
    public String readyCheck() {
//        log.info("<--------readyCheck------->");
        return "200";
    }

}
