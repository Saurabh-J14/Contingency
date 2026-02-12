package com.techlabs.apdcl.DataBase.Room;

import androidx.room.*;
import java.util.List;


@Dao
public interface CustomerDataDao {
    @Insert
    void insert(CustomerData customerData);

    @Query("SELECT * FROM customer_data WHERE applicationID = :applicationID")
    List<CustomerData> getCustomerDataByApplicationID(String applicationID);

    @Query("SELECT * FROM CUSTOMER_DATA WHERE customerNumber = :customerNumber AND applicationID = :applicationID")
    CustomerData getCustomerDataByCustomerNumber(String customerNumber, String applicationID);

    @Query("UPDATE CUSTOMER_DATA SET jsonString = :jsonString WHERE customerNumber = :customerNumber AND applicationID = :applicationID")
    void updateCustomerData(String customerNumber, String applicationID, String jsonString);
    @Query("DELETE FROM CUSTOMER_DATA WHERE jsonString LIKE '%' || :customerNumber || '%' AND applicationID = :applicationID")
    void deleteByCustomerNumber(String customerNumber, String applicationID);
    @Query("DELETE  FROM CUSTOMER_DATA")
    void deleteAll();
}
