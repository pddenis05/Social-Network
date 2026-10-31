package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import repository.Repository;

import java.util.*;

/**
 * Service providing graph analysis algorithms on the network.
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
        Map<String, List<String>> adjList = new HashMap<>();
        for (User u : userRepository.findAll()) {
            adjList.put(u.getUsername(), new ArrayList<>());
        }
        for (Friendship f : friendshipRepository.findAll()) {
            adjList.get(f.getUsername1()).add(f.getUsername2());
            adjList.get(f.getUsername2()).add(f.getUsername1());
        }
        return adjList;
    }

    /**
     * Computes the total number of connected components in the social graph.
     *
     * @return the number of separate communities
     */
    public int getNumberOfCommunities() {
        Map<String, List<String>> adjList = buildAdjacencyList();
        Set<String> visited = new HashSet<>();
        int count = 0;

        for (String user : adjList.keySet()) {
            if (!visited.contains(user)) {
                bfs(user, adjList, visited);
                count++;
            }
        }
        return count;
    }

    private List<String> bfs(String startNode, Map<String, List<String>> adjList, Set<String> visited) {
        List<String> component = new ArrayList<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            String node = queue.poll();
            component.add(node);
            for (String neighbor : adjList.get(node)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        return component;
    }

    /**
     * Finds the most sociable community, defined as the connected component
     * having the longest simple path.
     *
     * @return a list containing the usernames of the members in the most sociable community
     */
    public List<String> getMostSociableCommunity() {
        Map<String, List<String>> adjList = buildAdjacencyList();
        Set<String> globalVisited = new HashSet<>();
        List<String> mostSociableComponent = new ArrayList<>();
        int maxSociability = -1;

        for (String user : adjList.keySet()) {
            if (!globalVisited.contains(user)) {
                List<String> component = bfs(user, adjList, globalVisited);
                int longestPathInComponent = getLongestPathInComponent(component, adjList);
                if (longestPathInComponent > maxSociability) {
                    maxSociability = longestPathInComponent;
                    mostSociableComponent = component;
                }
            }
        }
        return mostSociableComponent;
    }

    private int getLongestPathInComponent(List<String> component, Map<String, List<String>> adjList) {
        int maxPath = 0;
        for (String node : component) {
            Set<String> visited = new HashSet<>();
            int currentMax = findLongestPathFromNode(node, adjList, visited);
            if (currentMax > maxPath) {
                maxPath = currentMax;
            }
        }
        return maxPath;
    }

    private int findLongestPathFromNode(String current, Map<String, List<String>> adjList, Set<String> visited) {
        visited.add(current);
        int maxPath = 0;
        for (String neighbor : adjList.get(current)) {
            if (!visited.contains(neighbor)) {
                maxPath = Math.max(maxPath, 1 + findLongestPathFromNode(neighbor, adjList, visited));
            }
        }
        visited.remove(current);
        return maxPath;
    }
}