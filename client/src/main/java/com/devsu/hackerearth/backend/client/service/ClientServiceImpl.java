package com.devsu.hackerearth.backend.client.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.client.exception.NotFoundException;
import com.devsu.hackerearth.backend.client.mapper.Mappers;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

@Service
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;
	private Mappers mappers;
	private final AccountEventService accountEventService;
	private static final String DEFAULT_NOT_FOUND_MESSAGE = "Client not found with ID: ";
	private static final String DEFAULT_NOT_NULL_MESSAGE = "IDs can't be null";

	@Autowired
	public ClientServiceImpl(ClientRepository clientRepository, Mappers mappers,
			AccountEventService accountEventService) {
		this.clientRepository = clientRepository;
		this.mappers = mappers;
		this.accountEventService = accountEventService;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ClientDto> getAll() {
		return clientRepository.findAll().stream().map(mappers.toClientDTO).collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public ClientDto getById(Long id) {
		if (id == null)
			throw new IllegalArgumentException(DEFAULT_NOT_NULL_MESSAGE);

		return clientRepository.findById(id).map(mappers.toClientDTO)
				.orElseThrow(() -> new NotFoundException(DEFAULT_NOT_FOUND_MESSAGE + id));
	}

	@Override
	@Transactional
	public ClientDto create(ClientDto clientDto) {
		Client clientToSave = mappers.toClientEntity.apply(clientDto);

		if (clientToSave == null)
			throw new IllegalArgumentException("New client cannot be null");

		Client saved = clientRepository.save(clientToSave);
		return mappers.toClientDTO.apply(saved);
	}

	@Override
	@Transactional
	public ClientDto update(ClientDto clientDto) {
		Long id = clientDto.getId();
		if (id == null)
			throw new IllegalArgumentException(DEFAULT_NOT_NULL_MESSAGE);

		return clientRepository.findById(id).map(existingClient -> {
			existingClient.setName(clientDto.getName());
			existingClient.setDni(clientDto.getDni());
			existingClient.setGender(clientDto.getGender());
			existingClient.setAge(clientDto.getAge());
			existingClient.setAddress(clientDto.getAddress());
			existingClient.setPhone(clientDto.getPhone());
			existingClient.setPassword(clientDto.getPassword());
			existingClient.setActive(clientDto.isActive());
			return mappers.toClientDTO.apply(clientRepository.save(existingClient));
		}).orElseThrow(() -> new NotFoundException(DEFAULT_NOT_FOUND_MESSAGE + clientDto.getId()));
	}

	@Override
	@Transactional
	public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
		return clientRepository.findById(id).map(existingClient -> {
			existingClient.setActive(partialClientDto.isActive());
			return mappers.toClientDTO.apply(clientRepository.save(existingClient));
		}).orElseThrow(() -> new NotFoundException(DEFAULT_NOT_FOUND_MESSAGE + id));
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if (id == null)
			throw new IllegalArgumentException(DEFAULT_NOT_NULL_MESSAGE);

		if (!clientRepository.existsById(id))
			throw new NotFoundException(DEFAULT_NOT_FOUND_MESSAGE + id);

		clientRepository.deleteById(id);

		accountEventService.notifyClientDeletion(id);
	}
}
