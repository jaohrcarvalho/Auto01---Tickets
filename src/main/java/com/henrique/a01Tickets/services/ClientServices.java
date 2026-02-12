package com.henrique.a01Tickets.services;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.henrique.a01Tickets.dto.ClientDTO;
import com.henrique.a01Tickets.entities.Client;
import com.henrique.a01Tickets.repository.ClientRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ClientServices {
	
	@Autowired
	private ClientRepository repository;
	
	@Transactional(readOnly = true)
	public Page<ClientDTO> findAllPaged(PageRequest pageRequest) {
		Page<Client> list = repository.findAll(pageRequest);
		return list.map(entity -> new ClientDTO(entity));
	}
	
	@Transactional(readOnly = true)
	public ClientDTO findByID(Long id) {
		Optional <Client> obj = repository.findById(id);
		Client entity = obj.orElseThrow(() -> new EntityNotFoundException ("Client not found"));
		return new ClientDTO(entity);
	}
	
	@Transactional
	public ClientDTO insert(ClientDTO dto) {
		try {
			Client entity = new Client();
			copyDtoToEntity(dto, entity);
			entity = repository.save(entity);
			return new ClientDTO(entity);
		}
		catch (DataIntegrityViolationException e){
			throw new DataIntegrityViolationException("Insert ERROR");
		}
	}
	
	@Transactional
	public ClientDTO update(Long id, ClientDTO dto) {
		try {
			Client entity = repository.getReferenceById(id);
			copyDtoToEntity(dto, entity);
			entity = repository.save(entity);
			return new ClientDTO(entity);
		}
		catch(EntityNotFoundException e) {
			throw new EntityNotFoundException("Client not found");
		}	
	}
	
	@Transactional
	public void delete(Long id) {
		if (!repository.existsById(id)){
			throw new EntityNotFoundException("Client not found");
		}
		
		try {
			repository.deleteById(id);
		}
		
		catch (DataIntegrityViolationException e) {
			throw new DataIntegrityViolationException("Integrity Violation");
		}
	}

	private void copyDtoToEntity(ClientDTO dto, Client entity) {
		entity.setName(dto.getName());
		entity.setCpf(dto.getCpf());
		entity.setIncome(dto.getIncome());
		entity.setBirthDate(dto.getBirthDate());
		entity.setChildren(dto.getChildren());
	}

}
