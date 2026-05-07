package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.portaluser.LoginPortalUserDto;
import com.identityengine.engine.dtos.portaluser.LoginResponseDto;
import com.identityengine.engine.dtos.portaluser.PortalUserResponseDto;
import com.identityengine.engine.dtos.portaluser.RegisterPortalUserDto;

public interface IPortalAuthService {

    PortalUserResponseDto register(RegisterPortalUserDto dto);

    LoginResponseDto login(LoginPortalUserDto dto);
}
