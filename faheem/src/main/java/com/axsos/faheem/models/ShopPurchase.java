package com.axsos.faheem.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// One thing a student bought with gold. Classroom items (bathroom pass,
// exam hint...) wait for the teacher to mark them done; skins are done at once.
@Entity
@Table(name="shop_purchases")
public class ShopPurchase {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch=FetchType.LAZY, optional=false)
	@JoinColumn(name="student_id", nullable=false)
	private Student student;

	// a ShopItem name, e.g. "EXAM_HINT"
	@Column(nullable=false, length=30)
	private String item;

	@Column(nullable=false)
	private int cost;

	@Column(nullable=false)
	private boolean done = false;

	@Column(nullable=false)
	private LocalDateTime boughtAt;

	public ShopPurchase() {}

	public ShopPurchase(Student student, ShopItem item, LocalDateTime boughtAt) {
		this.student = student;
		this.item = item.name();
		this.cost = item.getCost();
		this.done = item.isSkin();
		this.boughtAt = boughtAt;
	}

	public Long getId() { return id; }
	public Student getStudent() { return student; }
	public String getItem() { return item; }
	public ShopItem getShopItem() { return ShopItem.fromCode(item); }
	public int getCost() { return cost; }
	public boolean isDone() { return done; }
	public void setDone(boolean done) { this.done = done; }
	public LocalDateTime getBoughtAt() { return boughtAt; }
}
