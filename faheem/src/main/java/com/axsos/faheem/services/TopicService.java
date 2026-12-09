package com.axsos.faheem.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.axsos.faheem.models.Topic;
import com.axsos.faheem.repositories.TopicRepository;

@Service
public class TopicService {

	private final TopicRepository topicRepo;

	public TopicService(TopicRepository topicRepo) {
		this.topicRepo = topicRepo;
	}

	// the topics inside one subject
	public List<Topic> findBySubject(Long subjectId) {
		return topicRepo.findBySubjectIdOrderByIdAsc(subjectId);
	}

	// how many topics a subject has, without loading them
	public long countBySubject(Long subjectId) {
		return topicRepo.countBySubjectId(subjectId);
	}

	public Topic findById(Long id) {
		return topicRepo.findById(id).orElse(null);
	}
}
