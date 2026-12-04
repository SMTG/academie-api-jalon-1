package sn.supdeco.academieapi.service;


import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import sn.supdeco.academieapi.entity.Utilisateur;
import sn.supdeco.academieapi.repository.UtilisateurRepository;

@Service
public class UtilisateurDetailsService implements UserDetailsService {
    private final UtilisateurRepository utilisateurs;
    public UtilisateurDetailsService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }
    @Override
    public UserDetails loadUserByUsername(String username) {
        Utilisateur u = utilisateurs.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
        return User.withUsername(u.getUsername())
                .password(u.getMotDePasse())
                .roles(u.getRole().name()) // produit l'autorité ROLE_xxx
                .disabled(!u.isActif())
                .build();
    }
}