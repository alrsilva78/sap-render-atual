package com.sap.sap.Service;

import com.sap.sap.Entity.SequenciaProtocolo;
import com.sap.sap.Repository.SequenciaProtocoloRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProtocoloService {

    @Autowired
    private SequenciaProtocoloRepository sequenciaRepo;

    @Transactional
    public synchronized String gerarProtocoloPorTipo(String tipo) {
        String prefixo = mapearPrefixo(tipo);
        SequenciaProtocolo seq = sequenciaRepo.findForUpdateByPrefixo(prefixo);
        
        if (seq == null) {
            seq = new SequenciaProtocolo();
            seq.setPrefixo(prefixo);
            seq.setUltimoNumero(0L);
        }
        
        Long novoNumero = seq.getUltimoNumero() + 1;
        seq.setUltimoNumero(novoNumero);
        sequenciaRepo.save(seq);
        
        // Formata com dois dígitos (01, 02, ..., 99, 100, ...)
        String numeroFormatado = String.format("%02d", novoNumero);
        return prefixo + numeroFormatado;
    }

    private String mapearPrefixo(String tipo) {
        switch (tipo) {
            case "iluminacao":  return "IP";
            case "poda":        return "PD";
            case "tapa_buraco": return "TB";
            case "asfalto":     return "AF";
            case "coleta_lixo": return "CL";
            case "saneamento":  return "SN";
            default:            return "GE";
        }
    }
}