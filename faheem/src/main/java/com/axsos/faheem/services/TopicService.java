package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.TopicRepository;

@Service
public class TopicService {
	
	private final TopicRepository topicRepo;
	
	public TopicService(TopicRepository topicRepo) {
		this.topicRepo = topicRepo;
	}
}
