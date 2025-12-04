package com.cdac.cb.jwt.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.postgres.UserIdDto;
import com.cdac.cb.jwt.Dao.OTPDao;
import com.cdac.cb.jwt.Dao.UserDao;
import com.cdac.cb.jwt.Dto.FetchActiveStatusAndLoginAttemptsDTO;
import com.cdac.cb.jwt.entity.AuthenticateJwtResponse;
import com.cdac.cb.jwt.entity.JwtOtpRequest;
import com.cdac.cb.jwt.entity.JwtRequest;
import com.cdac.cb.jwt.entity.JwtResponse;
import com.cdac.cb.jwt.entity.OTP;
import com.cdac.cb.jwt.entity.Role;
import com.cdac.cb.jwt.entity.User;
import com.cdac.cb.jwt.jwtConfiguration.Encryption;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;

//import com.codebook.jwt.Dao.OTPDao;
//import com.codebook.jwt.Dao.UserDao;
//import com.codebook.jwt.entity.AuthenticateJwtResponse;
//import com.codebook.jwt.entity.JwtOtpRequest;
//import com.codebook.jwt.entity.JwtRequest;
//import com.codebook.jwt.entity.JwtResponse;
//import com.codebook.jwt.entity.OTP;
//import com.codebook.jwt.entity.User;
//import com.codebook.jwt.jwtConfiguration.Encryption;
//import com.codebook.jwt.util.JwtUtil;


// OPERATOR



@Service
public class JwtService implements UserDetailsService{
	
	
	
	@Autowired
    private JwtUtil jwtUtil;
	
	@Autowired
    private UserDao userDao;
	
	@Autowired
    private AuthenticationManager authenticationManager;
	
	@Autowired
	private OTPDao otpDao;
	
	@Autowired
	private Encryption encryption;
	
	@Autowired
	OtpEmailService otpEmailService;
	
	@Autowired
	ApprovedOutageRepo approvedOutageRepo;
	
	
	
	
	
	
	
	// The function below is the abstract function of the 'UserDetailsService'interface so we have to define it
	// this function provides the UserDetails object so that it can be used to generate JWT token
	
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        

    	User user = userDao.findById(username).get();
    	
        if (user != null) {
            return new org.springframework.security.core.userdetails.User(
                    user.getUserName(),
                    user.getUserPassword(),
                    getAuthority(user)
            );
        } else {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
    }
    	
    
    	
    
    
    	// This method is used to return the authorities for the current user (used in loadUserByUsername)
    	
    	private Set getAuthority(User user) {
    		Set<SimpleGrantedAuthority> authorities = new HashSet<>();
    		user.getRole().forEach(role -> {
    			authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRoleName()));
    		});
    		return authorities;
    	}

	
    
    

    public JwtResponse createJwtToken(JwtOtpRequest jwtOtpRequest) throws Exception {
    	System.out.println("data recieved on service layer = : "+jwtOtpRequest.toString());
        String userName = jwtOtpRequest.getUsername();
        String userOTP = jwtOtpRequest.getOtp();  // UserOTP is the otp that user has entered
        boolean otpVStatus = false;	
        ArrayList<String> roles = new ArrayList<>();

        
        // MATCHING OTP (userOTP with database encrypted OTP)
        OTP otp = otpDao.findByUsername(userName);
        System.out.println(" OTP Object = "+otp.toString());
        String otpFromDb = otp.getOtp();   // otpFromDb is the otp that is exracted from db that is encrypted
        
        
        try {
			
        	// Bcrypt internal method to check if the otp matches with internal encrypted OTP
            // the method takes two parameters(userOTP, otpFromDb) userOTP is in numeric form and otpFromDb 
            // is in encrypted form
            if(BCrypt.checkpw(userOTP, otpFromDb)==true) {
            	
            	otpVStatus = true;
            	System.out.println("otp verified...");
            	
            	
            	
            	
            	// calling the above method 
                final UserDetails userDetails = loadUserByUsername(userName);
                
                // calling the generateToken() method that actually generates the Token, it is present in 
                // JwtUtil class
                String newGeneratedToken = jwtUtil.generateToken(userDetails);
                
                
                // getting the user details for 'userName' from request and we already have the JwtToken
                // these two will be set to JwtResponse object to be sent to front end
                // as per requirement we are removing the whole user object and adding just the username
                User user = userDao.findById(userName).get();
                for(Role r : user.getRole()) {
                	
                	roles.add(r.getRoleName());
                }
                
                //AVK
                System.out.println("Deleting OTP for "+userName+" as it successfully login.");
                otpDao.deleteByUsername(userName);
                
                return new JwtResponse(user.getUserName(), newGeneratedToken,otpVStatus, roles);
            	
            	
            	
            	
            	
            	
            	
            }else {
            	System.out.println("wrong OTP");
            	
            	// when wrong otp is inserted 'null' jwtResponse object will be sent
//            	int i = 1/0;
            	return new JwtResponse(null, "No JWT Token Generated as OTP Invaild...",otpVStatus, roles);
            	
            }
        	
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception Occured at createJwtToken()... "+e);
			return new JwtResponse(null, "Exception Occured at createJwtToken()...",otpVStatus,roles);
		}
        
        
        
        
        
        
        

        
        
        
        
        
        
    }

    
    
    
    
    
    
    
    
    
    
    
//    	the authenticate() method to authenticate username and password
    	private Boolean authenticate(String userName, String userPassword) throws Exception {
    		
    		try {
            	System.out.println("authenticate  ... === "+userName+"  "+userPassword);

    			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userName, userPassword));
    			return true;
    			
    		} catch (DisabledException e) {
    			System.out.println("User is Disabled...");
    			e.printStackTrace();			
    		} catch (BadCredentialsException e) {
    			System.out.println("Bad Credentials ... ");
    			e.printStackTrace();
    		}catch (Exception e) {
    			System.out.println("Some other Exception occured at authentication ... ");
    			e.printStackTrace();
    		}
    		return false;
    		
    	}
	
    	
    	
    	
    	static int i=1;//AVK
    	
    	// authenticate username password '/login' controller calls this    	
    	public AuthenticateJwtResponse authenticateUserPassword(JwtRequest jwtRequest) {
    		
    		String userName = jwtRequest.getUserName();
    		String userPassword = jwtRequest.getUserPassword();
    		
    		String authMessage = "User Authenticated Successfully...";
    		boolean emailStatus = false; 
    		String generatedOtpTest = "000000";
    		System.out.println("Inside service layer");
    		char isActiveUser = 'I';
    		FetchActiveStatusAndLoginAttemptsDTO fetchActiveStatusAndLoginAttemptsDTO1=null;//AVK
    		FetchActiveStatusAndLoginAttemptsDTO fetchActiveStatusAndLoginAttemptsDTO2=null;//AVK
    		FetchActiveStatusAndLoginAttemptsDTO fetchActiveStatusAndLoginAttemptsDTO3=null;//AVK
    		
    		
            // the spring provides a authenticate() method to authenticate username and password
            // that method[authenticate()] we have to create inside this JwtService class 
            try {
//            	System.out.println("RES ... === "+userName+"  "+userPassword);
            	//authenticate username password
            	boolean res = authenticate(userName, userPassword);  
            	System.out.println("RES ... = "+ res);
            	
            	// Username /'OPERATOR'/  checkIsActive() .....................
            	
//            	try 
            	{
					System.out.println("EXTRACTING USER-ACTIVE STATUS ....");
					String currentUsername = userName;
					if(userName.equals("WRLDC"))currentUsername = "wrldc";
					isActiveUser = approvedOutageRepo.extractUserActiveStatus(currentUsername);
            		System.out.println("Extracted USER-ACTIVE STATUS =  "+isActiveUser);           		
            		
            		if(isActiveUser != 'A') {
            			System.out.println("User is Inactive Contact Admin !");
            			throw new InternalAuthenticationServiceException("User is Inactive Contact Admin !");
            		}
            		
            		
            		
				} 
//            	catch (Exception e) {
//					// TODO: handle exception
//					System.out.println("Exception occured while extracting user active status");
//					throw new InternalAuthenticationServiceException("user authentication failed !");
//					
//				}
            	
            	//checkIsActive status ........................................
            	
            	
            	
            	
            	
        		// extract role --------- start -------
        		List<String> uRoles = new ArrayList<>();
        		boolean hasRoleOp = false;
        		
        		try {
					System.out.println("Extracting roles for the user = "+userName);
					uRoles = approvedOutageRepo.extractUserRolesForAUser(userName);
					System.out.println(" The roles alloted are = "+uRoles.toString());
					
					if(uRoles.contains("Stakeholder")) {
						System.out.println("Stakeholder can not login here.");
						hasRoleOp = false;
						throw new IllegalStateException("Stakeholder can not login here.");
					}else if(uRoles.contains("Operator") || uRoles.contains("Admin")) {
						System.out.println("since the role is Operator/Admin , set hasRoleOp = true");
						hasRoleOp = true;
					}else {
						System.out.println("role list contains something other than Operator/Stakeholder/Admin , so we set hasRoleOp = false");
						hasRoleOp = false;
					}
					
				} catch (Exception e) {
					// TODO: handle exception
					System.out.println("Exception Occured at Service layer  ... : /login");
					e.printStackTrace();
//					throw new IllegalStateException("");
				}
        		// extract role --------- end -------           	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	
            	// if the userName provided is authenticated
            	if(res==true && hasRoleOp == true) {
            		// generate otp 
            		final String generatedOtp = generateOTP();
            		//generatedOtpTest = generatedOtp; //AVK
            		System.out.println("OTP  ="+generatedOtp);

            		// check if record exist in OTP table with current user(Delete if present)
            		if(otpDao.existsByUsername(userName)==true) {
            			System.out.println("======delete============="+userName);
            			System.out.println("user exist , updating OTP..");
            			otpDao.deleteByUsername(userName);
            		}
            		
            		
            		
            		// since the record in the database is either deleted from above or is not present 
            		// in any case we have to create a new OTP object and set values(otp and username)
            		// otp is encrypted before saving 
            		// and ultimately save that object in OTP table
            		OTP otpObj = new OTP();
            		otpObj.setOtp(encryption.encryptString(generatedOtp));
            		//otpObj.setId(1l);
            		otpObj.setId(++i);//AVK
            		otpObj.setUsername(userName);
            		
            		
            		// getting userId ********************** start
            		String userParam = userName;
            		if(userName.equals("WRLDC") == true) 
            			userParam = userName.toLowerCase();
            		
            		UserIdDto userIdDto = approvedOutageRepo.fetchingUserId(userParam);
            		int userId = userIdDto.getUser_id();
            		System.out.println("userId Extracted from database  = "+userId);
            		// getting userId ********************** end
            		
            		
            		otpObj.setUserId(userId);
            		
            		otpDao.save(otpObj);
            
            		System.out.println("================="+userId);
            		System.out.println("================="+otpObj);
            		
            		// after saving the otp we send the same OTP on stakeholder's email
            		// email sending call ssingh@cdac.in
            		try {
                    	emailStatus = otpEmailService.sendEmail(" "+generatedOtp, "body : xxxxxx is otp", "default@gmail.com",userParam);
//                    	emailStatus = true;  // for testing at wrldc

					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("exception occured in SMTP ");
						emailStatus = false;
						e.printStackTrace();
					}
                	
                	if(emailStatus==true)
                		System.out.println("Email sent ....");
                	
                	
                	
                	
                   	
                	// if correct id password sent then reset login attempt -----------------------start------------------
                	
                	try {
                		System.out.println("Resetting login_attempt value for username "+userName);
                		approvedOutageRepo.resetLoginAttemptAfterSuccessfulLogin(userName);
                		System.out.println("successfully reset the login_attempt to 5");
						
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception : Resetting the login_attempt value");
						e.printStackTrace();
					}
                	
                	// if correct id password sent then reset login attempt -----------------------end------------------
           
                	
                	
                	
                	
                	
                	
                	
                	
                	
                	
            		
            	}  // res == true if end
            	else {
            		
            		
            		// get number of attempts ==================start==============================
            		try {
                		System.out.println("userName used to extract no of login attempts = "+userName);
                		int loginAttemptRemaining = approvedOutageRepo.extractLoginAttemptRemaining(userName);
                		System.out.println("No of login attempts remaining "+loginAttemptRemaining);
                		
                		
                		if(loginAttemptRemaining == 0) {
                			System.out.println("Login Attempt remaining  = "+loginAttemptRemaining);
                			System.out.println("\n \n Locking the account..... \n ");
                			try {
                				approvedOutageRepo.lockingUserAccountRepo(userName);
								System.out.println("Account locked successfully ... ");
							} catch (Exception e) {
								// TODO: handle exception
								System.out.println("Exception while locking the Account with username = "+userName);
								e.printStackTrace();
							}
                		} // loginAttemptRemaining == 0 if end
                		else {
                			--loginAttemptRemaining;
                 			System.out.println("Login Attempt remaining  = "+loginAttemptRemaining);
                			System.out.println("\n \n No of attempt reduced ...  \n ");
                			
                			try {
								System.out.println("Updating reduced number of login attempts ... ");
								approvedOutageRepo.updatingLoginAttemptRepo(loginAttemptRemaining,userName);
								System.out.println("login attempts Updated Successfully ... ");
                				
							} catch (Exception e) {
								// TODO: handle exception
								System.out.println("Exception : Updating reduced number of login attempts ... ");
								e.printStackTrace();
							}
                			
                			
                		}
                		

					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception occured while extracting number of attempts ... ");
						e.printStackTrace();
					}

            		// get number of attempts ==================end==============================
            		
            		
            		
            		
            		
            		
            		
            		throw new InternalAuthenticationServiceException("user authentication failed !");
            	}
            	
            	//AVK
				fetchActiveStatusAndLoginAttemptsDTO1=userDao.fetchActiveStatusAndLoginAttemptsRepo(userName);
            	
//            	return new AuthenticateJwtResponse(userName,authMessage, emailStatus, generatedOtpTest );
            	//return new AuthenticateJwtResponse(userName,authMessage, emailStatus, dto );
            	return new AuthenticateJwtResponse(userName,authMessage, emailStatus,
            			fetchActiveStatusAndLoginAttemptsDTO1.getUser_active_status(),
            			fetchActiveStatusAndLoginAttemptsDTO1.getLogin_attempt());//AVK
            	
        		

            	
            	
			}catch(InternalAuthenticationServiceException e) {
        		System.out.println(userName+" : user does not exist ... authenticate() function failed ...");
        		e.printStackTrace();
        		System.out.println("userActive status  = "+isActiveUser);
        		System.out.println("exception message = "+e.getMessage());
        		
        		//authMessage = "User authentication failure...";
        		authMessage = "Invalid username or password.";//AVK
        		if(isActiveUser != 'A') 
        			authMessage = e.getMessage();
        		
        		emailStatus = false;
        		
        		fetchActiveStatusAndLoginAttemptsDTO2=userDao.fetchActiveStatusAndLoginAttemptsRepo(userName);//AVK
//        		return new AuthenticateJwtResponse(userName,authMessage, emailStatus, generatedOtpTest  );
        		//return new AuthenticateJwtResponse(userName,authMessage, emailStatus  );
        		return new AuthenticateJwtResponse(userName,authMessage, emailStatus,
            			fetchActiveStatusAndLoginAttemptsDTO2.getUser_active_status(),
            			fetchActiveStatusAndLoginAttemptsDTO2.getLogin_attempt());//AVK
			}
            catch (Exception e) {
				// TODO: handle exception
				System.out.print("exception occured at user password authentication ...");
				e.printStackTrace();
				authMessage= e.getMessage();
				
				fetchActiveStatusAndLoginAttemptsDTO3=userDao.fetchActiveStatusAndLoginAttemptsRepo(userName);//AVK
//				return new AuthenticateJwtResponse(userName,authMessage, emailStatus, generatedOtpTest );
				//return new AuthenticateJwtResponse(userName,authMessage, emailStatus );
				return new AuthenticateJwtResponse(userName,authMessage, emailStatus,
            			fetchActiveStatusAndLoginAttemptsDTO3.getUser_active_status(),
            			fetchActiveStatusAndLoginAttemptsDTO3.getLogin_attempt());//AVK
			}
            
    		
    		
    	}
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	// Generating OTP 
    	public static String generateOTP() {
            
            Random random = new Random();
            long otp= 100000 + random.nextInt(900000);        
            return String.valueOf(otp);
        }
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
    	
	
}

