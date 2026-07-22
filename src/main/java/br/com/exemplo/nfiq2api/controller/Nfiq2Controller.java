package br.com.exemplo.nfiq2api.controller;

import br.com.exemplo.nfiq2api.dto.GetNfiq2Request;
import br.com.exemplo.nfiq2api.dto.GetNfiq2Response;
import br.com.exemplo.nfiq2api.dto.GetListNfiq2Request;
import br.com.exemplo.nfiq2api.service.Nfiq2Service;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class Nfiq2Controller {

    private final Nfiq2Service nfiq2Service;

    public Nfiq2Controller(Nfiq2Service nfiq2Service) {
        this.nfiq2Service = nfiq2Service;
    }

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("status", "UP");
    }

    @PostMapping("/getNfiq2")
    public ResponseEntity<GetNfiq2Response> getNfiq2(@Valid @RequestBody GetNfiq2Request request) {
        GetNfiq2Response response = nfiq2Service.executeWithRequestLimit(() ->
            nfiq2Service.compute(
                request.getWsqBase64(),
                request.getFingerPosition(),
                request.getPpi()
            )
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/getListNfiq2")
    public ResponseEntity<List<GetNfiq2Response>> getListNfiq2(@Valid @RequestBody GetListNfiq2Request request) {
        List<GetNfiq2Response> response = nfiq2Service.executeWithRequestLimit(() ->
            nfiq2Service.computeList(request.getImages())
        );
        return ResponseEntity.ok(response);
    }
}
