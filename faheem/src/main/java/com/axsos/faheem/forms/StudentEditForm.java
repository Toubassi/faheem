package com.axsos.faheem.forms;

import java.util.ArrayList;
import java.util.List;

public class StudentEditForm extends StudentCreationForm {

	private List<Long> subjectIds = new ArrayList<>();

	@Override
	public void setPassword(String password) {
		super.setPassword(password != null && password.isEmpty() ? null : password);
	}

	public List<Long> getSubjectIds() { return subjectIds; }
	public void setSubjectIds(List<Long> subjectIds) { this.subjectIds = subjectIds; }
}
