package com.devsu.hackerearth.backend.client.mapper;

import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;

@Component
public class ClientMapper {

    public ClientDto toDto(Client client) {

        if (client == null) {
            return null;
        }

        ClientDto clientDto = new ClientDto();

        clientDto.setId(client.getId());
        clientDto.setDni(client.getDni());
        clientDto.setName(client.getName());
        clientDto.setGender(client.getGender());
        clientDto.setAge(client.getAge());
        clientDto.setAddress(client.getAddress());
        clientDto.setPhone(client.getPhone());
        clientDto.setPassword(client.getPassword());
        clientDto.setActive(client.isActive());

        return clientDto;
    }

    public Client toEntity(ClientDto clientDto) {

        if (clientDto == null) {
            return null;
        }

        Client client = new Client();

        client.setId(clientDto.getId());
        client.setDni(clientDto.getDni());
        client.setName(clientDto.getName());
        client.setGender(clientDto.getGender());
        client.setAge(clientDto.getAge());
        client.setAddress(clientDto.getAddress());
        client.setPhone(clientDto.getPhone());
        client.setPassword(clientDto.getPassword());
        client.setActive(clientDto.isActive());
    
        return client;

    }

}
