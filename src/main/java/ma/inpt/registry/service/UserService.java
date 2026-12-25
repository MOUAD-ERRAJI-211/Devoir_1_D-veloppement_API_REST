package ma.inpt.registry.service;

import ma.inpt.registry.dao.MlModelRepository;
import ma.inpt.registry.dao.UserRepository;
import ma.inpt.registry.dto.LocationDto;
import ma.inpt.registry.dto.UserCreate;
import ma.inpt.registry.dto.UserUpdate;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.dto.Views.UserFull;
import ma.inpt.registry.dto.Views.UserPreview;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.model.Location;
import ma.inpt.registry.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MlModelRepository modelRepository;

    @Transactional(readOnly = true)
    public PageResponse<UserPreview> list(int page, int limit) {
        return Paging.toResponse(
                userRepository.findAll(Paging.byDateDesc(page, limit, "registerDate")), Mapper::userPreview);
    }

    @Transactional(readOnly = true)
    public UserFull get(String id) {
        return Mapper.userFull(find(id));
    }

    @Transactional
    public UserFull create(UserCreate body) {
        if (userRepository.existsByEmail(body.email())) {
            throw new ApiException(ErrorCode.BODY_NOT_VALID, "email already used");
        }
        User user = new User();
        user.setTitle(body.title() == null ? "" : body.title());
        user.setFirstName(body.firstName());
        user.setLastName(body.lastName());
        user.setEmail(body.email());
        user.setOrganization(body.organization());
        user.setDateOfBirth(body.dateOfBirth());
        user.setPhone(body.phone());
        user.setPicture(body.picture());
        user.setLocation(toLocation(body.location()));
        return Mapper.userFull(userRepository.save(user));
    }

    /** Mise a jour partielle : un champ absent (null) n'est pas modifie. */
    @Transactional
    public UserFull update(String id, UserUpdate body) {
        User user = find(id);
        if (body.title() != null) user.setTitle(body.title());
        if (body.firstName() != null) user.setFirstName(body.firstName());
        if (body.lastName() != null) user.setLastName(body.lastName());
        if (body.organization() != null) user.setOrganization(body.organization());
        if (body.dateOfBirth() != null) user.setDateOfBirth(body.dateOfBirth());
        if (body.phone() != null) user.setPhone(body.phone());
        if (body.picture() != null) user.setPicture(body.picture());
        if (body.location() != null) user.setLocation(toLocation(body.location()));
        return Mapper.userFull(user);
    }

    /**
     * Suppression en cascade : les modeles de l'utilisateur, leurs evaluations
     * et les evaluations qu'il a publiees sont supprimes (ON DELETE CASCADE en base).
     */
    @Transactional
    public IdResponse delete(String id) {
        userRepository.delete(find(id));
        return new IdResponse(id);
    }

    @Transactional(readOnly = true)
    public PageResponse<ModelPreview> models(String id, int page, int limit) {
        find(id);
        return Paging.toResponse(
                modelRepository.findByOwnerId(id, Paging.byDateDesc(page, limit, "publishDate")),
                Mapper::modelPreview);
    }

    User find(String id) {
        Paging.checkId(id);
        return userRepository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    private static Location toLocation(LocationDto dto) {
        if (dto == null) {
            return null;
        }
        return new Location(dto.street(), dto.city(), dto.state(), dto.country(), dto.timezone());
    }
}
