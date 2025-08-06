package com.cms.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.cms.exception.AssociateInvalidException;
import com.cms.model.Associate;
import com.cms.repository.AssociateRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class AssociateServiceImpl implements IAssociateService {
	
	private Logger logger = LoggerFactory.getLogger(AssociateServiceImpl.class);

	@Autowired
	private AssociateRepository associateRepository;

	@Autowired
	SequenceGeneratorService sequenceGeneratorService;

	public Associate addAssociate(Associate aObj) throws AssociateInvalidException {
		// TODO Auto-generated method stub
		String associateId = sequenceGeneratorService.generateSequence();
		aObj.setAssociateId(associateId);
		Associate associate;
		try {
			associate = associateRepository.save(aObj);
		} catch (Exception e) {
			throw new AssociateInvalidException("AssociateId already exists");
		}

		return associate;

	}

	public Associate viewByAssociateId(String associateId) throws AssociateInvalidException {
		// TODO Auto-generated method stub
		Associate associate = associateRepository.findById(associateId).orElse(null);
		if (associate == null) {
			throw new AssociateInvalidException("Invalid Associate Id");
		}
		return associate;
	}

	public Associate updateAssociate(String associateId, String associateAddress) throws AssociateInvalidException {
		// TODO Auto-generated method stub

		Associate associate = associateRepository.findById(associateId).orElse(null);
		if (associate == null) {
			throw new AssociateInvalidException("AssociateId does not exists");
		} else {
			associate.setAssociateAddress(associateAddress);
			associateRepository.save(associate);
			return associate;
		}

	}

	public List<Associate> viewAll() {
		List<Associate> associateList = null;
		associateList = associateRepository.findAll();
		return associateList;

	}

}
