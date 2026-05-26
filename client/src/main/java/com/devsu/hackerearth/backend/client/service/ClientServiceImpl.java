package com.devsu.hackerearth.backend.client.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.client.exception.BadRequestException;
import com.devsu.hackerearth.backend.client.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.client.mapper.ClientMapper;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

@Service
@Transactional
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;
	private final ClientMapper clientMapper;

	public ClientServiceImpl(ClientRepository clientRepository, ClientMapper clientMapper) {
		this.clientRepository = clientRepository;
		this.clientMapper = clientMapper;
	}

	@Override
	public List<ClientDto> getAll() {
		// Get all clients
		List<Client> clients = clientRepository.findAll();

		return clients.stream().map(clientMapper::toDto).collect(Collectors.toList());
	}

	@Override
	public ClientDto getById(Long id) {
		// Get clients by id
		if (id == null) {
			throw new BadRequestException("Client id is required");
		}

		Client client = clientRepository.findById(id).orElseThrow(
				() -> new ResourceNotFoundException("Client not found with id: " + id));

		return clientMapper.toDto(client);
	}

	@Override
	public ClientDto create(ClientDto clientDto) {
		// Create client
		if (clientRepository.existsClientByDni(clientDto.getDni())) {
			throw new BadRequestException(("Client with dni: " + clientDto.getDni() + " already exists"));
		}

		Client client = clientMapper.toEntity(clientDto);
		Client saveClient = clientRepository.save(client);

		return clientMapper.toDto(saveClient);
	}

	@Override
	public ClientDto update(ClientDto clientDto) {
		// Update client
		Client existClient = clientRepository.findById(clientDto.getId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Client with id: " + clientDto.getId() + " not found"));

		Optional<Client> dniClient = clientRepository.findByDni(clientDto.getDni());

		if (dniClient.isPresent() && !dniClient.get().getId().equals(clientDto.getId())) {

			throw new BadRequestException("Client with dni: " + clientDto.getDni() + " already exists");
		}

		existClient.setDni(clientDto.getDni());
		existClient.setName(clientDto.getName());
		existClient.setGender(clientDto.getGender());
		existClient.setAge(clientDto.getAge());
		existClient.setAddress(clientDto.getAddress());
		existClient.setPhone(clientDto.getPhone());
		existClient.setPassword(clientDto.getPassword());
		existClient.setActive(clientDto.isActive());

		Client updatedClient = clientRepository.save(existClient);

		return clientMapper.toDto(updatedClient);
	}

	@Override
	public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
		// Partial update account
		if (id == null) {
			throw new BadRequestException("Client id is required");
		}

		Client client = clientRepository.findById(id).orElseThrow(
				() -> new ResourceNotFoundException("Client not found with id: " + id));

		client.setActive(partialClientDto.isActive());

		Client updatedClient = clientRepository.save(client);

		return clientMapper.toDto(updatedClient);
	}

	@Override
	public void deleteById(Long id) {
		// Delete client
		if (id == null) {
			throw new BadRequestException("Client id is required");
		}

		Client client = clientRepository.findById(id).orElseThrow(
				() -> new ResourceNotFoundException("Client not found with id: " + id));

		clientRepository.delete(client);
	}
}
