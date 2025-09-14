package org.dawid.backend;


import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Test {

    @GetMapping("/test")
    public String test(){
        return "test";
    }

    @GetMapping("/nowy")
    @PreAuthorize("hasRole('CLIENT_ADMIN')")
    public String nowy(){
        return "nowyAS dASD asd asd asd";
    }

    @GetMapping("/test2")
    public String test2(){
        return "test2";
    }

}
