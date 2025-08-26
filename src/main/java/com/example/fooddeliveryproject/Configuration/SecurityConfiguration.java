//package com.example.fooddeliveryproject.Configuration;
//
//import com.example.fooddeliveryproject.ExceptionHandling.CustomAccessDeniedHandler;
////import com.example.fooddeliveryproject.ExceptionHandling.CustomAuthenticationEntryPoint;
//import com.example.fooddeliveryproject.User.UserAccountRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.ProviderManager;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//@RequiredArgsConstructor
//public class SecurityConfiguration {
//    private final JwtAuthFilter jwtAuthFilter;
//    private final UserAccountRepository userRepo;
//    private final CustomAccessDeniedHandler customAccessDeniedHandler;
//    //private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
//
//
//    @Bean
//    public AuthenticationManager authenticationManager(UserDetailsService uds, PasswordEncoder encoder) {
//        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
//        provider.setUserDetailsService(uds);
//        provider.setPasswordEncoder(encoder);
//        return new ProviderManager(provider);
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder(12); // BCrypt hashing
//    }
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//                .csrf(csrf -> csrf.disable())
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(auth -> auth
//                        //permit All
//                        .requestMatchers("/user/register", "/user/login").permitAll()
//                        .requestMatchers(HttpMethod.POST, "/payment/order/{orderId}/pay").permitAll()
//
//
//                                .requestMatchers(HttpMethod.GET,"/customer").hasRole("USER")
//
//
//                        // Customer
//                                .requestMatchers(HttpMethod.POST, "/customer").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.GET, "/customer/{id}").hasRole("USER")
//                                .requestMatchers(HttpMethod.POST, "/customer/bulk").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.GET, "/customer/*").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.PUT, "/customer/*").hasAnyRole("ADMIN","USER")
//                                .requestMatchers(HttpMethod.GET,"/customer").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.DELETE,"/customer/all").hasRole("ADMIN")
//
//                                // Create foods (Admin only)
//                                .requestMatchers(HttpMethod.POST, "/foods/hotel/add").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.POST, "/foods/{hotelId}/foods").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.POST, "/foods/add").hasRole("ADMIN")
//
//                                // View foods (Both USER & ADMIN)
//                                .requestMatchers(HttpMethod.GET, "/foods/all").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/foods/{id}").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/foods/hotel/{id}").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/foods/hotel/{id}/search").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/foods/List").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/foods/hotels").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/foods/filter").hasAnyRole("ADMIN", "USER")
//
//                                // Update foods (Admin only)
//                                .requestMatchers(HttpMethod.PUT, "/foods/{id}").hasRole("ADMIN")
//
//                            // Delete foods (Admin only)
//                                .requestMatchers(HttpMethod.DELETE, "/foods/{id}").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.DELETE, "/foods/all").hasRole("ADMIN")
//
//                               //Hotel
//                                .requestMatchers(HttpMethod.GET, "/hotels", "/hotels/{id}", "/hotels/by-location", "/hotels/filter")
//                                .hasAnyRole("USER", "ADMIN")
//
//                                .requestMatchers(HttpMethod.POST, "/hotels").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.POST, "/hotels/bulk").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.POST, "/hotels/{id}").hasRole("USER") // add rating to hotel
//
//                                .requestMatchers(HttpMethod.PUT, "/hotels/{id}").hasRole("ADMIN")
//
//                                .requestMatchers(HttpMethod.DELETE, "/hotels/{id}", "/hotels/all").hasRole("ADMIN")
//
//
//                                // Hotel Rating Endpoints
//                                .requestMatchers(HttpMethod.POST, "/hotelRating").hasRole("USER")
//                                .requestMatchers(HttpMethod.GET, "/hotelRating", "/hotelRating/{id}")
//                                .hasAnyRole("USER", "ADMIN")
//                                .requestMatchers(HttpMethod.PUT, "/hotelRating/{id}").hasRole("USER")
//                                .requestMatchers(HttpMethod.DELETE, "/hotelRating/{id}").hasRole("ADMIN")
//
//                                //Order
//
//                                // Order Endpoints
//                                .requestMatchers(HttpMethod.POST, "/order/create/{customerId}").hasRole("USER")
//                                .requestMatchers(HttpMethod.POST, "/order/place").hasRole("USER")
//                                .requestMatchers(HttpMethod.GET, "/order/{orderId}").hasAnyRole("USER", "ADMIN")
//                                .requestMatchers(HttpMethod.GET, "/order").hasRole("ADMIN") // getAllOrders
//                                .requestMatchers(HttpMethod.GET, "/order/filter-orders").hasRole("ADMIN")
//
//                                .requestMatchers(HttpMethod.PUT, "/order/{orderId}/status").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.PATCH, "/order/{orderId}/assign-deliveryman/{deliverymanId}").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.POST, "/order/assign/{orderId}").hasRole("ADMIN")
//
//                                .requestMatchers(HttpMethod.POST, "/order/deliver/{orderId}").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.PUT, "/order/deliver/{orderId}").hasRole("ADMIN")
//
//                                .requestMatchers(HttpMethod.PUT, "/order/cancel/{orderId}").hasRole("USER")
//                                .requestMatchers(HttpMethod.DELETE, "/order/{orderId}").hasRole("ADMIN")
//
//                                .requestMatchers(HttpMethod.POST, "/payment").hasRole("USER")
//                                .requestMatchers(HttpMethod.GET, "/payment").hasAnyRole("USER", "ADMIN")
//                                .requestMatchers(HttpMethod.GET, "/payment/{id}").hasAnyRole("USER", "ADMIN")
//                                .requestMatchers(HttpMethod.PUT, "/payment/{id}").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.DELETE, "/payment/{id}").hasRole("ADMIN")
//                               // .requestMatchers(HttpMethod.POST, "/payment/order/{orderId}/pay").hasRole("USER")
//                                .requestMatchers(HttpMethod.POST, "/orders/{orderId}/confirm").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.PUT, "/orders/{orderId}/discount").hasRole("ADMIN")
//
//                                //Bill
//
//                                .requestMatchers(HttpMethod.GET, "/bill").hasRole("ADMIN")               // list bills
//                                .requestMatchers(HttpMethod.POST, "/bill").hasRole("ADMIN")              // create bill
//                                .requestMatchers(HttpMethod.GET, "/bill/*").hasAnyRole("ADMIN", "USER")  // get bill by id
//                                .requestMatchers(HttpMethod.PUT, "/bill/*").hasRole("ADMIN")             // update bill
//                                .requestMatchers(HttpMethod.DELETE, "/bill/*").hasRole("ADMIN")          // delete bill
//                                .requestMatchers(HttpMethod.GET, "/bill/*/generate-bill").hasAnyRole("ADMIN", "USER") // generate bill
//                                .requestMatchers(HttpMethod.GET, "/bill/filter").hasRole("ADMIN")        // filter bills
//
//
//                                //Delivery
//
//                                .requestMatchers(HttpMethod.POST, "/delivery").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.GET, "/delivery").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/delivery/{id}").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.PUT, "/delivery/{id}").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.DELETE, "/delivery/{id}").hasRole("ADMIN")
//
//                                .requestMatchers(HttpMethod.POST, "/delivery/rate/{id}").hasRole("USER")
//                                .requestMatchers(HttpMethod.GET, "/delivery/top-rated").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/delivery/rating").hasAnyRole("ADMIN", "USER")
//
//                                .requestMatchers(HttpMethod.PUT, "/delivery/{orderId}/deliver").hasRole("ADMIN")
//
//
//
//                                //DeliverymanDetails
//                                // Create & Update Ratings → USER
//                                .requestMatchers(HttpMethod.POST, "/deliveryRating").hasRole("USER")
//                                .requestMatchers(HttpMethod.PUT, "/deliveryRating/{id}").hasRole("USER")
//
//                                // View Ratings → USER & ADMIN
//                                .requestMatchers(HttpMethod.GET, "/deliveryRating").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/deliveryRating/{id}").hasAnyRole("ADMIN", "USER")
//
//                                // Delete Ratings → only ADMIN (to prevent fake reviews staying forever)
//                                .requestMatchers(HttpMethod.DELETE, "/deliveryRating/{id}").hasRole("ADMIN")
//                        .requestMatchers(HttpMethod.POST, "/order/orders/{orderId}/confirm").hasRole("ADMIN")
//
//
//                                // Deliveryman management - only ADMIN
//                                .requestMatchers(HttpMethod.POST, "/deliverymanDetails").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.PUT, "/deliverymanDetails/{id}").hasRole("ADMIN")
//                                .requestMatchers(HttpMethod.DELETE, "/deliverymanDetails/{id}").hasRole("ADMIN")
//
//                                // Viewing - both USER & ADMIN
//                                .requestMatchers(HttpMethod.GET, "/deliverymanDetails").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/deliverymanDetails/{id}").hasAnyRole("ADMIN", "USER")
//                                .requestMatchers(HttpMethod.GET, "/deliverymanDetails/available-high-rated").hasAnyRole("ADMIN", "USER")
//
//                        // --- Delivery Endpoints ---
//                        .requestMatchers(HttpMethod.POST, "/delivery").hasRole("ADMIN")
//                        .requestMatchers(HttpMethod.GET, "/delivery", "/delivery/{id}").hasAnyRole("ADMIN", "USER")
//                        .requestMatchers(HttpMethod.PUT, "/delivery/{id}").hasRole("ADMIN")
//                        .requestMatchers(HttpMethod.DELETE, "/delivery/{id}").hasRole("ADMIN")
//
//                        .requestMatchers(HttpMethod.POST, "/delivery/rate/{id}").hasRole("USER")
//                        .requestMatchers(HttpMethod.GET, "/delivery/top-rated", "/delivery/rating").hasAnyRole("ADMIN", "USER")
//                        .requestMatchers(HttpMethod.PUT, "/delivery/{orderId}/deliver").hasRole("ADMIN")
//
//
//                        .requestMatchers(HttpMethod.PUT, "{customerId}/food/{foodId}").hasRole("USER")
//
//                        .anyRequest().authenticated()
//                )
//                .exceptionHandling(ex -> ex
//                        //.authenticationEntryPoint(customAuthenticationEntryPoint) // 401
//                        .accessDeniedHandler(customAccessDeniedHandler)
//                )
//                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
//        return http.build();
//    }
//}
