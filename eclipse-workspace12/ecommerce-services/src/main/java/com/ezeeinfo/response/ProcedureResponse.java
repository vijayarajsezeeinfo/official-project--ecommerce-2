package com.ezeeinfo.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProcedureResponse {

	private String pcrCode;
	private Integer pitRowCount;

}
