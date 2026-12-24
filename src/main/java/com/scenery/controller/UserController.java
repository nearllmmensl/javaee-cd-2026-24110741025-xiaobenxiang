package com.scenery.controller;

import com.scenery.entity.Follow;
import com.scenery.entity.User;
import com.scenery.repository.AlbumRepository;
import com.scenery.repository.CommentRepository;
import com.scenery.repository.FavoriteRepository;
import com.scenery.repository.FollowRepository;
import com.scenery.repository.LikeRecordRepository;
import com.scenery.repository.UserRepository;
import com.scenery.service.AlbumService;
import com.scenery.service.InteractService;
import com.scenery.service.PhotoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final PhotoService photoService;
    private final AlbumService albumService;
    private final AlbumRepository albumRepository;
    private final FavoriteRepository favoriteRepository;
    private final LikeRecordRepository likeRecordRepository;
    private final CommentRepository commentRepository;
    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final InteractService interactService;

    private User getCurrentUser(HttpSession session) {
        Object o = session.getAttribute("currentUser");
        if (o instanceof User u) return u;
        return null;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        model.addAttribute("user", user);
        model.addAttribute("photoCount", photoService.getByUploader(user, 0, 1).getTotalElements());
        model.addAttribute("albumCount", albumRepository.findByOwnerIdOrderByCreateTimeDesc(user.getId(), PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("favoriteCount", favoriteRepository.findByUserIdOrderByCreateTimeDesc(user.getId(), PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("followingCount", followRepository.countByFollowerId(user.getId()));
        model.addAttribute("followerCount", followRepository.countByFollowingId(user.getId()));
        model.addAttribute("myAlbums", albumService.myAlbums(user, 0, 12).getContent());
        model.addAttribute("myFavorites", favoriteRepository.findByUserIdOrderByCreateTimeDesc(user.getId(), PageRequest.of(0, 12)).getContent());
        return "user-profile";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id,
                       @RequestParam(defaultValue = "0") int page,
                       HttpSession session, Model model) {
        User target = userRepository.findById(id).orElse(null);
        if (target == null) return "redirect:/explore";
        User current = getCurrentUser(session);
        if (current != null && current.getId().equals(target.getId())) {
            return "redirect:/user/profile";
        }
        org.springframework.data.domain.Page<com.scenery.entity.Photo> photos =
                photoService.getPublicByUploader(id, page, 12);
        model.addAttribute("targetUser", target);
        model.addAttribute("photos", photos);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", photos.getTotalPages());
        model.addAttribute("following", interactService.isFollowing(id, current));
        model.addAttribute("followerCount", followRepository.countByFollowingId(id));
        model.addAttribute("followingCount", followRepository.countByFollowerId(id));
        return "user-view";
    }

    @GetMapping("/photos")
    public String myPhotos(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        return "redirect:/photo/my";
    }

    @GetMapping("/favorites")
    public String favorites(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        model.addAttribute("user", user);
        model.addAttribute("favorites", favoriteRepository.findByUserIdOrderByCreateTimeDesc(user.getId()));
        return "user-favorites";
    }

    @GetMapping("/discover")
    public String discover(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        List<User> users = userRepository.findAll().stream()
                .filter(u -> !u.getId().equals(user.getId()))
                .toList();
        return connectionPage(model, user, users, "发现用户", "关注其他摄影爱好者，回到主页查看你的关注和粉丝", "discover", "暂时没有可关注的新用户");
    }

    @GetMapping("/following")
    public String following(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        List<User> users = followRepository.findByFollowerIdOrderByCreateTimeDesc(user.getId())
                .stream().map(Follow::getFollowing).toList();
        return connectionPage(model, user, users, "我的关注", "你关注的所有用户", "following", "你还没有关注其他用户");
    }

    @GetMapping("/followers")
    public String followers(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        List<User> users = followRepository.findByFollowingIdOrderByCreateTimeDesc(user.getId())
                .stream().map(Follow::getFollower).toList();
        return connectionPage(model, user, users, "我的粉丝", "关注你的所有用户", "followers", "暂时还没有用户关注你");
    }

    @PostMapping("/{id}/follow")
    public String toggleFollow(@PathVariable Long id,
                               @RequestParam(defaultValue = "discover") String from,
                               HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        if (!id.equals(user.getId()) && userRepository.existsById(id)) {
            interactService.toggleFollow(id, user);
        }
        if ("view".equals(from)) return "redirect:/user/view/" + id;
        String page = switch (from) {
            case "following" -> "following";
            case "followers" -> "followers";
            default -> "discover";
        };
        return "redirect:/user/" + page;
    }

    private String connectionPage(Model model, User currentUser, List<User> users,
                                  String title, String subtitle, String active, String emptyText) {
        model.addAttribute("user", currentUser);
        model.addAttribute("title", title);
        model.addAttribute("subtitle", subtitle);
        model.addAttribute("active", active);
        model.addAttribute("emptyText", emptyText);
        model.addAttribute("userCards", users.stream().map(u -> new UserCard(
                u,
                followRepository.countByFollowerId(u.getId()),
                followRepository.countByFollowingId(u.getId()),
                interactService.isFollowing(u.getId(), currentUser)
        )).toList());
        return "user-connections";
    }

    public record UserCard(User user, long followingCount, long followerCount, boolean followed) {
    }
}
