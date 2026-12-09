package com.axsos.faheem.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.axsos.faheem.models.StudentProgress;
import com.axsos.faheem.models.Topic;
import com.axsos.faheem.repositories.StudentProgressRepository;

@Service
public class StudentProgressService {

	// the line between weak, growing and mastered - used by both pages
	public static final int WEAK_BELOW = 50;
	public static final int MASTERED_FROM = 80;

	private final StudentProgressRepository studentProgressRepo;

	public StudentProgressService(StudentProgressRepository studentProgressRepository) {
		this.studentProgressRepo = studentProgressRepository;
	}

	/*
	 * One student's mastery for every topic they have touched, as
	 * topicId -> percentage.
	 *
	 * A Map, not a List, because the JSP needs to look mastery up by
	 * topic while it is printing the rows: ${masteryByTopic[topic.id]}.
	 * One database call for the whole page instead of one per topic.
	 *
	 * A topic the student has never attempted is simply not in the map.
	 */
	public Map<Long, Integer> masteryByTopic(Long studentId) {
		Map<Long, Integer> mastery = new HashMap<>();
		for (StudentProgress progress : studentProgressRepo.findByStudentId(studentId)) {
			mastery.put(progress.getTopic().getId(), progress.getMasteryPercentage());
		}
		return mastery;
	}

	/*
	 * Mastery for a whole subject: the average across its topics.
	 *
	 * A topic with no progress row counts as 0, not as missing. If it
	 * were skipped, a student who had done one topic perfectly would
	 * show 100% for the whole subject, which is wrong.
	 */
	public int averageMastery(List<Topic> topics, Map<Long, Integer> masteryByTopic) {
		if (topics.isEmpty()) {
			return 0;
		}
		int total = 0;
		for (Topic topic : topics) {
			total += masteryFor(topic.getId(), masteryByTopic);
		}
		return total / topics.size();
	}

	// mastery for one topic, 0 when the student has not attempted it
	public int masteryFor(Long topicId, Map<Long, Integer> masteryByTopic) {
		Integer value = masteryByTopic.get(topicId);
		return value == null ? 0 : value;
	}

	// the topics this student is weakest on, within a given list
	public List<Topic> weakTopics(List<Topic> topics, Map<Long, Integer> masteryByTopic) {
		List<Topic> weak = new java.util.ArrayList<>();
		for (Topic topic : topics) {
			if (masteryFor(topic.getId(), masteryByTopic) < WEAK_BELOW) {
				weak.add(topic);
			}
		}
		return weak;
	}

	public int countAttempted(Long studentId) {
		return studentProgressRepo.findByStudentId(studentId).size();
	}
}
