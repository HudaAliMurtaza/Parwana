package com.parwana.db.factory;

import com.parwana.db.*;
import com.parwana.db.dao.*;

/**
 * [GoF — Factory Method] + [GRASP — Low Coupling]
 * Centralizes DAO instantiation so controllers never depend on concrete DAO classes.
 */
public class DAOFactory {

    public static CampDAOInterface getCampDAO() { return new CampDAO(); }

    public static RefugeeDAOInterface getRefugeeDAO() { return new RefugeeDAO(); }

    public static NGODAOInterface getNGODAO() { return new NGODAO(); }

    public static TaskDAOInterface getTaskDAO() { return new TaskDAO(); }

    public static ResourceDAOInterface getResourceDAO() { return new ResourceDAO(); }

    public static RedZoneAreaDAOInterface getRedZoneAreaDAO() { return new RedZoneAreaDAO(); }

    public static FundSourceDAOInterface getFundSourceDAO() { return new FundSourceDAO(); }

    public static FundAllocationDAOInterface getFundAllocationDAO() { return new FundAllocationDAO(); }

    public static DeliveryTransactionDAOInterface getDeliveryTransactionDAO() { return new DeliveryTransactionDAO(); }

    public static DistributionTransactionDAOInterface getDistributionTransactionDAO() { return new DistributionTransactionDAO(); }

    public static UserDAOInterface getUserDAO() { return new UserDAO(); }
}
