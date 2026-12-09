package com.axsos.faheem.dto;
//DTO - Data Transfer Object, a class that carries info between different parts of the application.


public class TopicPerformance {
	
	 private Long topicId;
	    private String topicName;
	    private int totalQuestions;
	    private int correctAnswers;

	    public TopicPerformance(Long topicId, String topicName) {

	        this.topicId = topicId;
	        this.topicName = topicName;
	        this.totalQuestions = 0;
	        this.correctAnswers = 0;
	    }

	    public Long getTopicId() {
	        return topicId;
	    }

	    public String getTopicName() {
	        return topicName;
	    }

	    public int getTotalQuestions() {
	        return totalQuestions;
	    }

	    public int getCorrectAnswers() {
	        return correctAnswers;
	    }

	    // Count an answer
	    public void addAnswer(boolean correct) {

	        totalQuestions++;

	        if (correct) {
	            correctAnswers++;
	        }
	    }

	    // Calculate the percentage
	    public int getPercentage() {

	        if (totalQuestions == 0) {
	            return 0;
	        }

	        return (int) Math.round(
	                correctAnswers * 100.0 / totalQuestions);
	    }

	    // Determine the performance level
	    public String getStatus() {

	        if (getPercentage() >= 80) {
	            return "Strong";
	        }

	        if (getPercentage() >= 60) {
	            return "Developing";
	        }

	        return "Needs Practice";
	    }
}
