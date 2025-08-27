package com.guibedan.springsecurity.service;

import com.guibedan.springsecurity.controller.dto.CreateTweetDto;
import com.guibedan.springsecurity.controller.dto.FeedDto;
import com.guibedan.springsecurity.controller.dto.FeedItemDto;
import com.guibedan.springsecurity.entities.Role;
import com.guibedan.springsecurity.entities.Tweet;
import com.guibedan.springsecurity.repository.TweetRepository;
import com.guibedan.springsecurity.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class TweetService {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;

    public TweetService(TweetRepository tweetRepository, UserRepository userRepository) {
        this.tweetRepository = tweetRepository;
        this.userRepository = userRepository;
    }


    public Long createTweet(CreateTweetDto tweetDto, JwtAuthenticationToken token) {
        var user = userRepository.findById(UUID.fromString(token.getName()));

        if (user.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        var tweet = new Tweet();
        tweet.setUser(user.get());
        tweet.setContent(tweetDto.content());

        return tweetRepository.save(tweet).getTweetId();
    }

    public void deleteTweet(Long tweetId, JwtAuthenticationToken token) {
        var user = userRepository.findById(UUID.fromString(token.getName()));

        if (user.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        var tweet = tweetRepository.findById(tweetId);

        if (tweet.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tweet not found");
        }

        boolean isAdmin = user.get().getRoles()
                .stream().anyMatch(role -> role.getName().equalsIgnoreCase(Role.Values.ADMIN.name()));

        if (!tweet.get().getUser().equals(user.get()) && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User not authorized");
        }

        tweetRepository.deleteById(tweetId);
    }

    public FeedDto feedList(int page, int pageSize) {
        var tweets = tweetRepository.findAll(PageRequest.of(page, pageSize, Sort.Direction.DESC, "creationTimeStamp"))
                .map(tweet -> new FeedItemDto(tweet.getTweetId(), tweet.getContent(), tweet.getUser().getUsername()));

        return new FeedDto(tweets.getContent(), page, pageSize, tweets.getTotalPages(), tweets.getTotalElements());
    }
}
