package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.client.controller.ClientController;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;
import com.devsu.hackerearth.backend.client.service.ClientService;

@SpringBootTest
public class sampleTest {

	private ClientService clientService = mock(ClientService.class);
	private ClientController clientController = new ClientController(clientService);

    @Autowired
    private ClientRepository clientRepository;

    @Test
    void createClientTest() {
        // Arrange
        ClientDto newClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        ClientDto createdClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        when(clientService.create(newClient)).thenReturn(createdClient);

        // Act
        ResponseEntity<ClientDto> response = clientController.create(newClient);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdClient, response.getBody());
    }

    @Test
    void testClientEntity(){
        //Arrange
        Client client = new Client();
        client.setName("Test");
        client.setPassword("1234");
        client.setActive(true);

        //Act - Assert
        assertEquals("Test", client.getName());
        assertEquals("1234", client.getPassword());
        assertTrue(client.isActive());
    }

    //integration test (F6)
    @Test
    void integrationTestClientDatabase() {
        //Arrange
        Client client = new Client();
        client.setName("Integration Client");
        client.setDni("1234567890");
        client.setGender("Male");
        client.setAge(27);
        client.setAddress("Fake st 123");
        client.setPhone("9999999999");
        client.setPassword("pass1234");
        client.setActive(true);

        //Act
        Client saved = clientRepository.save(client);

        //Assert
        assertNotNull(saved.getId());
        assertEquals("Integration Client", saved.getName());
        
        //clean up
        clientRepository.deleteById(saved.getId());
    }
}
