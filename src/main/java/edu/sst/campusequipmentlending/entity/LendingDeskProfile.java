package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lending_desk_profiles")
public class LendingDeskProfile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(length = 1000)
	private String description;

	@ElementCollection
	@CollectionTable(name = "lending_desk_profile_tags", joinColumns = @JoinColumn(name = "profile_id"))
	@OrderColumn(name = "tag_order")
	@Column(name = "tag", nullable = false)
	private List<String> tag = new ArrayList<>();

	@OneToMany(mappedBy = "owner")
	private List<EquipmentItem> listings = new ArrayList<>();

	public LendingDeskProfile() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<String> getTag() {
		return tag;
	}

	public void setTag(List<String> tag) {
		this.tag.clear();
		this.tag.addAll(tag);
	}

	public List<EquipmentItem> getListings() {
		return listings;
	}

	public void setListings(List<EquipmentItem> listings) {
		this.listings = listings;
	}
}
