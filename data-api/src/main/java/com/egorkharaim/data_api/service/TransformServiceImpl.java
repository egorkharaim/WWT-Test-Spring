package com.egorkharaim.data_api.service;

import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class TransformServiceImpl implements TransformService {
    @Override
    public String transform(String text) {
        return text.toUpperCase(Locale.ROOT);
    }

}
