package com.example.petstore.adoption.api.soap.mapper;

import com.example.petstore.adoption.domain.port.in.AdoptPetCommand;
import com.example.petstore.adoption.domain.port.in.AdoptionResult;
import com.example.petstore.adoption.domain.model.Owner;
import com.example.petstore.adoption.domain.model.PetId;
import com.example.petstore.adoption.soap.contract.AdoptPetRequest;
import com.example.petstore.adoption.soap.contract.AdoptPetResponse;
import com.example.petstore.adoption.soap.contract.PetStatus;
import org.springframework.stereotype.Component;

/**
 * Traduce entre las clases JAXB del contrato SOAP y el caso de uso. Las clases JAXB no salen de este módulo.
 */
@Component
public class AdoptionSoapMapper {

    public AdoptPetCommand toCommand(AdoptPetRequest request) {
        return new AdoptPetCommand(new PetId(request.getPetId()), new Owner(request.getOwnerName()));
    }

    public AdoptPetResponse toResponse(AdoptionResult result) {
        AdoptPetResponse response = new AdoptPetResponse();
        response.setPetId(result.petId().value());
        response.setPetName(result.petName());
        response.setStatus(PetStatus.fromValue(result.status().name()));
        response.setOwnerName(result.owner().name());
        return response;
    }
}
