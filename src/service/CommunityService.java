package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import repository.Repository;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 - Service providing graph analysis algorithms on the network.

 */
public class CommunityService {
    private final Repository<String, User> userRepository;
    private final Repository<Tuple<String, String>, Friendship> friendshipRepository;

    public CommunityService(Repository<String, User> userRepository,
                            Repository<Tuple<String, String>, Friendship> friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    private Map<String, List<String>> buildAdjacencyList() {
        Map<String, List<String>> adjList = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .collect(Collectors.toMap(User::getUsername, u -> new ArrayList<>()));

        StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .forEach(f -> {
                    adjList.computeIfPresent(f.getUsername1(), (k, neighbors) -> {
                        neighbors.add(f.getUsername2());
                        return neighbors;
                    });
                    adjList.computeIfPresent(f.getUsername2(), (k, neighbors) -> {
                        neighbors.add(f.getUsername1());
                        return neighbors;
                    });
                });

        return adjList;
    }

    private List<List<String>> getAllComponents(Map<String, List<String>> adjList) {
        Set<String> visited = new HashSet<>();
        List<List<String>> components = new ArrayList<>();

        adjList.keySet().stream()
                .filter(user -> !visited.contains(user))
                .forEach(user -> components.add(bfs(user, adjList, visited)));

        return components;
    }

    /**
     - Computes the total number of connected components in the social graph.

     *
     -
     @return the number of separate communities
     */
    public int getNumberOfCommunities() {
        return getAllComponents(buildAdjacencyList()).size();
    }

    private List<String> bfs(String startNode, Map<String, List<String>> adjList, Set<String> visited) {
        List<String> component = new ArrayList<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            String node = queue.poll();
            component.add(node);
            adjList.getOrDefault(node, Collections.emptyList()).stream()
                    .filter(visited::add)
                    .forEach(queue::add);
        }
        return component;
    }

    /**
     - Finds the most sociable community, defined as the connected component

     - having the longest simple path.

     *
     -
     @return a list containing the usernames of the members in the most sociable community
     */
    public List<String> getMostSociableCommunity() {
        Map<String, List<String>> adjList = buildAdjacencyList();
        List<List<String>> components = getAllComponents(adjList);

        return components.stream()
                .max(Comparator.comparingInt(component -> getLongestPathInComponent(component, adjList)))
                .orElseGet(ArrayList::new);
    }

    private int getLongestPathInComponent(List<String> component, Map<String, List<String>> adjList) {
        return component.stream()
                .mapToInt(node -> findLongestPathFromNode(node, adjList, new HashSet<>()))
                .max()
                .orElse(0);
    }

    private int findLongestPathFromNode(String current, Map<String, List<String>> adjList, Set<String> visited) {
        visited.add(current);
        int maxPath = adjList.getOrDefault(current, Collections.emptyList()).stream()
                .filter(neighbor -> !visited.contains(neighbor))
                .mapToInt(neighbor -> 1 + findLongestPathFromNode(neighbor, adjList, visited))
                .max()
                .orElse(0);
        visited.remove(current);
        return maxPath;
    }
}