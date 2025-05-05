package com.gallery.photos.Services;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.gallery.photos.controller.CuentaRepository;
import com.gallery.photos.controller.ImageDownloadRepository;
import com.gallery.photos.controller.ImageFavoriteRepository;
import com.gallery.photos.controller.ImageLikeRepository;
import com.gallery.photos.controller.ImageRepository;
import com.gallery.photos.controller.ImageViewRepository;
import com.gallery.photos.modelo.Cuenta;
import com.gallery.photos.modelo.Image;
import com.gallery.photos.modelo.ImageDownload;
import com.gallery.photos.modelo.ImageFavorite;
import com.gallery.photos.modelo.ImageLike;
import com.gallery.photos.modelo.ImageView;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class ImageInteractionService {

    @Autowired
    private ImageDownloadRepository downloadRepo;

    @Autowired
    private ImageFavoriteRepository favoriteRepo;

    @Autowired
    private ImageLikeRepository likeRepo;

    @Autowired
    private ImageViewRepository viewRepo;

    @Autowired
    private CuentaRepository cuentaRepo;

    @Autowired
    private ImageRepository imageRepo;

    public void saveDownload(String imageId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Cuenta cuenta = cuentaRepo.findByEmail(email);
        Image image = imageRepo.findByExternalId(imageId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));
        ImageDownload download = new ImageDownload();
        download.setCuenta(cuenta);
        download.setImage(image);
        downloadRepo.save(download);
    }

    public void saveFavorite(String imageId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Cuenta cuenta = cuentaRepo.findByEmail(email);
        Image image = imageRepo.findByExternalId(imageId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));
        ImageFavorite favorite = new ImageFavorite();
        favorite.setCuenta(cuenta);
        favorite.setImage(image);
        favoriteRepo.save(favorite);
    }

    public void saveLike(String imageId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Cuenta cuenta = cuentaRepo.findByEmail(email);
        Image image = imageRepo.findByExternalId(imageId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));

        if (likeRepo.existsByCuentaAndImage(cuenta, image)) {
            throw new RuntimeException("Ya diste like a esta imagen");
        }

        ImageLike like = new ImageLike();
        like.setCuenta(cuenta);
        like.setImage(image);
        likeRepo.save(like);
    }

     public void saveView(String imageId, HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Cuenta cuenta = null;

        // Verifica si hay un usuario autenticado
        if (authentication != null && authentication.isAuthenticated()
            && !"anonymousUser".equals(authentication.getPrincipal())) {
            String email = authentication.getName();
            cuenta = cuentaRepo.findByEmail(email);
        }

        // Buscar la imagen
        Image image = imageRepo.findByExternalId(imageId)
            .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));

        // Crear la vista
        ImageView view = new ImageView();
        view.setCuenta(cuenta);
        view.setImage(image);
        view.setViewedAt(LocalDateTime.now());

        // Capturar IP, User-Agent, SessionId
        view.setIpAddress(getClientIp(request));
        view.setUserAgent(request.getHeader("User-Agent"));
        view.setSessionId(request.getSession().getId());

        viewRepo.save(view);
    }

    // Utilidad para obtener IP real
    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isEmpty()) {
            return forwarded.split(",")[0];
        }
        return request.getRemoteAddr();
    }

    public void removeLike(String imageId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Cuenta cuenta = cuentaRepo.findByEmail(email);
        Image image = imageRepo.findByExternalId(imageId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));

        ImageLike like = likeRepo.findByCuentaAndImage(cuenta, image)
                .orElseThrow(() -> new RuntimeException("Like no encontrado"));

        likeRepo.delete(like);
    }

    public void removeFavorite(String imageId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Cuenta cuenta = cuentaRepo.findByEmail(email);
        Image image = imageRepo.findByExternalId(imageId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));

        ImageFavorite favorite = favoriteRepo.findByCuentaAndImage(cuenta, image)
                .orElseThrow(() -> new RuntimeException("Like no encontrado"));

        favoriteRepo.delete(favorite);
    }

    public boolean hasUserLikedImage(String externalId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return false;
            }

            String email = authentication.getName();
            Cuenta cuenta = cuentaRepo.findByEmail(email);
            if (cuenta == null)
                return false;

            Optional<Image> optionalImage = imageRepo.findByExternalId(externalId);
            if (optionalImage.isEmpty())
                return false;

            Image image = optionalImage.get();

            return likeRepo.existsByCuentaAndImage(cuenta, image);
        } catch (Exception e) {
            e.printStackTrace(); // Puedes cambiar esto por un logger si deseas
            return false;
        }
    }

    public Map<String, Long> getStatsForImage(String imageId) {
        Map<String, Long> stats = new HashMap<>();
        Image image = imageRepo.findByExternalId(imageId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));
        ;
        stats.put("downloads", downloadRepo.countDownloadsByImageId(image.getId_imagen()));
        stats.put("favorites", favoriteRepo.countFavoritesByImageId(image.getId_imagen()));
        stats.put("likes", likeRepo.countLikesByImageId(image.getId_imagen()));
        stats.put("views", viewRepo.countViewsByImageId(image.getId_imagen()));
        return stats;
    }
}
