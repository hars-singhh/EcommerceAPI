package E_Commerce_website.E_commerce.dto;

import lombok.Data;

@Data
public class ReturnReplaceRequest {

	 private Integer orderId;
	    private Integer productId;
	    private String type;
	    private String reason;
	    private String note;
	
	    
	
}
