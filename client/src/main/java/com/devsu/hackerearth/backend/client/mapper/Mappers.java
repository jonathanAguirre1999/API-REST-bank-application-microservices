package com.devsu.hackerearth.backend.client.mapper;

import java.util.function.Function;

import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;

@Component
public class Mappers {
    
    //MAPPER CLIENT TO DTO
    public final Function<Client, ClientDto> toClientDTO = client -> 
    new ClientDto(
        client.getId(), 
        client.getDni(), client.getName(),
        client.getPassword(), 
        client.getGender(), client.getAge(), 
        client.getAddress(), 
        client.getPhone(), 
        client.isActive()
    );

    //MAPPER DTO TO CLIENT
    public final Function<ClientDto, Client> toClientEntity = dto -> {
        Client c = new Client();
        c.setName(dto.getName());
        c.setDni(dto.getDni());
        c.setGender(dto.getGender());
        c.setAge(dto.getAge());
        c.setAddress(dto.getAddress());
        c.setPhone(dto.getPhone());
        c.setPassword(dto.getPassword());
        c.setActive(dto.isActive());
        return c;
    };

    

}
