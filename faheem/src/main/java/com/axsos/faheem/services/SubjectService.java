package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.SubjectRepository;

@Service
public class SubjectService {
	private final SubjectRepository subjectRepo;
	
	public SubjectService(SubjectRepository subjectRepo) {
		this.subjectRepo = subjectRepo;
	}
}
