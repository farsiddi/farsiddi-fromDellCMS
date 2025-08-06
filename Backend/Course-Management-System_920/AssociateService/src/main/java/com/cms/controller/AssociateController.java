package com.cms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cms.exception.AssociateInvalidException;
import com.cms.model.Associate;
import com.cms.service.AssociateServiceImpl;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/associate")
public class AssociateController {

	@Autowired
	private AssociateServiceImpl associateService;

	@PostMapping("/addAssociate")
	public ResponseEntity<?> addAssociate(@RequestBody Associate associate) {
		try {
			Associate associateObj = associateService.addAssociate(associate);
			return ResponseEntity.ok(associateObj);
		} catch (AssociateInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
		catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
	}

	@PutMapping("/updateAssociate/{associateId}/{associateAddr}")
	public ResponseEntity<?> updateAssociate(@PathVariable String associateId, @PathVariable String associateAddr) {
		try {
			Associate updatedAssociate = associateService.updateAssociate(associateId, associateAddr);
			if (updatedAssociate != null) {
				return ResponseEntity.ok(updatedAssociate);
			} else {
				return ResponseEntity.notFound().build();
			}
		} catch (AssociateInvalidException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
		catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
	}

	@GetMapping("/viewByAssociateId/{associateId}")
	public ResponseEntity<?> viewByAssociateId(@PathVariable String associateId) {
		try {
			Associate associate = associateService.viewByAssociateId(associateId);
			if (associate != null) {
				return ResponseEntity.ok(associate);
			} else {
				return ResponseEntity.notFound().build();
			}
		} catch (AssociateInvalidException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
		catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
	}

	@GetMapping("/viewAll")
	public ResponseEntity<?> viewAllAssociates() {
		try {
			List<Associate> associates = associateService.viewAll();
			return ResponseEntity.ok(associates);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		
	}

}
