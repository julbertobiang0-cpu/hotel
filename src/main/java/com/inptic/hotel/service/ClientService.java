package com.inptic.hotel.service;

import com.inptic.hotel.entity.Client;
import com.inptic.hotel.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    @Transactional(readOnly = true)
    public Page<Client> lister(String q, int page, int taille) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), taille, Sort.by("nom").ascending());
        return clientRepository.rechercher(q == null ? "" : q.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Client trouver(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable : " + id));
    }

    @Transactional
    public Client enregistrer(Client client) {
        return clientRepository.save(client);
    }

    @Transactional
    public void supprimer(Long id) {
        clientRepository.deleteById(id);
    }
}