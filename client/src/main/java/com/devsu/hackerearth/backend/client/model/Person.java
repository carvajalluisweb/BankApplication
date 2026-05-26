package com.devsu.hackerearth.backend.client.model;

import javax.persistence.Column;
import javax.persistence.MappedSuperclass;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@MappedSuperclass
public class Person extends Base {

	@Column(name = "dni", unique = true, nullable = false)
	private String dni;

	private String name;
	private String gender;
	private int age;
	private String address;
	private String phone;
}
