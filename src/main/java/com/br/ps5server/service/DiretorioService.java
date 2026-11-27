package com.br.ps5server.service;

import com.br.ps5server.dto.DiretorioDTO;

public interface DiretorioService {

    /** Lista as unidades de disco disponíveis (D:, E:, F:, ...). */
    DiretorioDTO listarRaizes();

    /** Lista as subpastas do caminho informado, para navegação. */
    DiretorioDTO listarSubdiretorios(String caminho);
}
