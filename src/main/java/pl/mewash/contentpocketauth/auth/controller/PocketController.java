package pl.mewash.contentpocketauth.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/web-pocket")
public class PocketController {

    @PostMapping("/start")
    public ResponseEntity<?> startSession() {
        // TODO: k8s pod creation for active user ContentPocket JPro session
        return ResponseEntity.ok().build();
    }
}
