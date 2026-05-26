package com.devsu.hackerearth.backend.client.model.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientDto {

	private Long id;

	@NotBlank(message = "Dni is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "Dni must contain exactly 10 digits")
	private String dni;

	@NotBlank(message = "Name is required")
	private String name;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@NotBlank(message = "Password is required")
	private String password;

	@NotBlank(message = "Gender is required")
	private String gender;

	private int age;

	@NotBlank(message = "Address is required")
	private String address;

	@NotBlank(message = "Phone is required")
	private String phone;

	@NotNull(message = "Status is required")
	private boolean active;
}
