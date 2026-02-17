package com.example.demo.controller;

import com.example.demo.dto.UrlRequestDTO;
import com.example.demo.dto.UrlResposeDTO;
import com.example.demo.service.UrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    @RequestMapping("/shorten")
    @PostMapping()
    public ResponseEntity<UrlResposeDTO> shortenUrl(@RequestBody UrlRequestDTO url){
        return ResponseEntity.ok(urlService.saveUrl(url));
    }

    @GetMapping("/{hash}")
    public ResponseEntity<HttpStatus> redirectToUrl(@PathVariable String hash){
        String url = urlService.getUrlFromHash(hash);
        if (url == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(url));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

}
