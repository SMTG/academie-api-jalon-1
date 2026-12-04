package sn.supdeco.academieapi.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record NoteRequest(@NotNull @DecimalMin("0.0") @DecimalMax("20.0") BigDecimal note) { }