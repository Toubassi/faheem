package com.axsos.faheem.models;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


@Entity
@Table(name="subjects")
public class Subject {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message="Subject name is required")
	@Size(max=80, message="Subject name must be at most 80 characters")
	@Column(nullable=false, unique=true, length=80)
	private String name;

	@Column(name = "display_name", length = 80)
	private String displayName;

	@Size(max=500, message="Description must be at most 500 characters")
	@Column(length=500)
	private String description;

	@Column(length=120)
	private String icon;

	// the teacher who owns this subject
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="teacher_id", nullable=false)
	private Teacher teacher;

	@OneToMany(mappedBy="subject", cascade=CascadeType.ALL)
	private List<Topic> topics = new ArrayList<>();

	// students this subject has been assigned to
	@ManyToMany(mappedBy="assignedSubjects")
	private List<Student> students = new ArrayList<>();

	public Subject() {}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getName() { return displayName == null ? name : displayName; }
	public void useTeacherScopedName(String displayName) {
		// Existing databases have a global unique index on the original name column.
		this.name = UUID.randomUUID().toString();
		this.displayName = displayName;
	}
	public void setName(String name) { this.name = name; }
	public void setDisplayName(String displayName) { this.displayName = displayName; }

	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }

	public String getIcon() { return icon; }
	public void setIcon(String icon) { this.icon = icon; }

	public Teacher getTeacher() { return teacher; }
	public void setTeacher(Teacher teacher) { this.teacher = teacher; }

	public List<Topic> getTopics() { return topics; }
	public void setTopics(List<Topic> topics) { this.topics = topics; }

	public List<Student> getStudents() { return students; }
	public void setStudents(List<Student> students) { this.students = students; }
}
