package com.guibedan.springsecurity.controller;

import com.guibedan.springsecurity.controller.dto.CreateTweetDto;
import com.guibedan.springsecurity.controller.dto.FeedDto;
import com.guibedan.springsecurity.service.TweetService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/tweets")
public class TweetController {

    private final TweetService tweetService;

    public TweetController(TweetService tweetService) {
        this.tweetService = tweetService;
    }

    @PostMapping
    public ResponseEntity<Void> createTweet(@RequestBody CreateTweetDto tweetDto, JwtAuthenticationToken token) {
        var tweetId = tweetService.createTweet(tweetDto, token);
        return ResponseEntity.created(URI.create("/tweets/" + tweetId)).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTweet(@PathVariable Long id, JwtAuthenticationToken token) {
        tweetService.deleteTweet(id, token);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<FeedDto> feed(@RequestParam(value = "page", defaultValue = "0") int page,
                                        @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        var feedDto = tweetService.feedList(page, pageSize);
        return ResponseEntity.ok(feedDto);
    }

}
