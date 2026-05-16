package com.parwana.service;

/**
 * [GoF — Factory Method] + [GRASP — Low Coupling]
 * Centralizes service instantiation so controllers never call 'new' on service classes.
 */
public class ServiceFactory {

    public static RefugeeService getRefugeeService() { return new RefugeeService(); }

    public static CampService getCampService() { return new CampService(); }

    public static NgoService getNgoService() { return new NgoService(); }

    public static ResourceService getResourceService() { return new ResourceService(); }

    public static FundService getFundService() { return new FundService(); }

    public static RedZoneService getRedZoneService() { return new RedZoneService(); }
}
