package com.gdufe.metacoin.repository;

import com.gdufe.metacoin.entity.AddressBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddressBookRepository extends JpaRepository<AddressBook, Long> {

    List<AddressBook> findByOwnerAddressInOrderByCreatedAtDesc(List<String> ownerAddresses);

    List<AddressBook> findAllByOrderByCreatedAtDesc();
}
