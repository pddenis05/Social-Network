--Laborator 3

1. Functionarea RepositoryFactory
    -este implementat ca un Simple Factory si este punctul din aplicatie unde se instantiaza
    implementarile de repository
    -la initializare, fabrica citeste fisierul config.properties intr-un bloc de try with
    resources. Se determina tipul de repository, daca lipseste se arunca RepositoryException
    -Trecerea la baza de date se va face exclusiv prin modificarea tipului de repository in
    config.properties si implementarea metodelor in fisierele UserDBRepository si FriendshipDBRepository
2. Tratarea fisierului lipsa si a liniilor corupte
    -Gestionarea persistentei e centralizata in clasa AbstractFileRepository
    -Fisier inexistent: se apeleaza loadData(), daca file.exists() returneza false, aplicatia porneste
    cu un repository gol in memorie. Fisierul e salvat pe disc la prima operatie save()
    -Linii corupte: Strategia de raportare si ignorare; procesarea fiecarei linii se face intr un bloc
    try-catch. Daca linia nu respecta una dintre reguli, se afiseaza un avertisment care mentioneaza
    nr liniei, fisierul si cauza. Am ales metoda asta pentru a asigura toleranta la erori si permiterea pornirii aplicatiei
    indiferent de existenta unei linii problematice
3.Principii SOLID
 -SRP : Fiecare clasa are o singura sarcina pe care o acopera: UserValidator si Friendship validator au
 responsabilitatea de a verifica constrangerile pe atribute, clasele repo se ocupa cu stocarea, service-urile
 gestioneaza logica si alg. de graf
 -OCP : Clasa AbstractFileRepository e deschisa pentru extindere prin derivare, dar inchisa pt modificare(load si save)
 -LSP : Orice clasa derivata(InMemoryRepository, etc) poate substitui complet interfata fara sa rupa contractul
 metodei
 -DIP : Serviciile si main depind strict de abstractiunea Repository<ID,E> nu de clase concrete. Instantierea este delegata
 de RepositoryFactory.
 4.Sabloane de proiectare
 -Simple Factory, in RepositoryFactory : centralizarea si izolarea instantierii repository-urilor dupa configurarea din
 config.properties
 -Template Method, in AbstractFileRepository : Metoda schelet loadData() defineste alg de citire, parsare si validare, iar metoda
 extractEntity ia toate atributele extrase si in functie de entitatea trimisa, creeaza obiectul.
 -Strategy, in Validator<E> :  interfata defineste comportamentul general, iar clasele UserValidator si FriendshipValidator sunt
 strategiile concrete (la fel si pt interfata Repository)

 --Laborator 4

 1) Justificare decizii arhitecturale
   a)Compozitie cu Function vs Template Method:
   Pentru fisiere s-a optat pentru compozitie, adica FileRepository<ID,E>, eliminandu-se clasele UserFileRepository si
   FriendshipFileRepository, deoarece:
   - Respectam principiul Favor composition over Inheritance
   -Decuplarea logicii de input ouput de algoritmul specific de serializare al fiecarei entitati prin parametrizare cu Function<E,String>
   si Function<String,E>
   -Eliminarea claselor inutile si folosirea referintelor la metode statice definite in entitati(User::fromCsv)
   -Mentenabilitate, formatul sau regulile de conversie pot fi modificate la runtime fara a crea noi subclase
   b)Decizia legat de Optional in Repository:
   S-a pastrat returnarea null/entitate in semnatura interfetei Repository<ID,E> pentru a mentine compatibilitatea cu contractul existent si
   a evita modificarea fortata a tuturor implementarilor.
   Impachetarea in Optional se face la nivelul Service(de ex, Optional.ofNullable(repo.find(id)))

 2)Tabel inainte / dupa cu buclele inlocuite

 ------------------------------------------------------------------------------------------------------------------------------------------
 Clasa             | Metoda                  | Inainte (Lab 3)                      | Dupa (Lab 4 - Pipeline Stream / Functional)
 ------------------------------------------------------------------------------------------------------------------------------------------
 UserService       | removeUser              | Doua bucle for clasice si o lista    | StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                   |                         | auxiliara pentru a aduna si sterge   |   .filter(f -> f.getUsername1().equals(user) || f.getUsername2().equals(user))
                   |                         | prieteniile utilizatorului.          |   .map(Friendship::getId)
                   |                         |                                      |   .toList()
                   |                         |                                      |   .forEach(friendshipRepository::delete);
 ------------------------------------------------------------------------------------------------------------------------------------------
 CommunityService  | buildAdjacencyList      | Bucla for-each pe toti utilizatorii  | StreamSupport.stream(userRepository.findAll().spliterator(), false)
                   |                         | pentru popularea cheilor hartii.     |   .collect(Collectors.toMap(User::getUsername, u -> new ArrayList<>()));
 ------------------------------------------------------------------------------------------------------------------------------------------
 CommunityService  | getMostSociableCommunity| Bucla for-each peste utilizatori si  | components.stream()
                   |                         | verificare manuala if (current > max)|   .max(Comparator.comparingInt(c -> getLongestPathInComponent(c, adjList)))
                   |                         | pentru componenta conexa maxima.     |   .orElseGet(ArrayList::new);
 ------------------------------------------------------------------------------------------------------------------------------------------
 CommunityService  | getLongestPathInComponent| Bucla for-each peste nodurile din   | component.stream()
                   |                         | componenta si actualizare maxPath.   |   .mapToInt(node -> findLongestPathFromNode(node, adjList, new HashSet<>()))
                   |                         |                                      |   .max()
                   |                         |                                      |   .orElse(0);
 ------------------------------------------------------------------------------------------------------------------------------------------
 FileRepository    | writeToFile             | Bucla for-each pe entitati si        | StreamSupport.stream(super.findAll().spliterator(), false)
                   |                         | adaugare manuala de linii CSV.       |   .map(entityToLine)
                   |                         |                                      |   .collect(Collectors.toList());
                   |                         |                                      | urmat de Files.write.
 ------------------------------------------------------------------------------------------------------------------------------------------
 ConsoleUI         | run (case 7 & 8)        | Bucle for-each pentru afisarea       | userService.getAllUsers().forEach(System.out::println);
                   |                         | utilizatorilor si a prieteniilor.    | friendshipService.getAllFriendships().forEach(System.out::println);
 ------------------------------------------------------------------------------------------------------------------------------------------

 3)Interfete functionale utilizate:
 -Validator<E>: adnotata cu @FunctionalInterface, cu metoda default andThen
 -Predicate<E>: utilizata in metoda default findAll(Predicate<E>) din Repository si UserCriteria
 -Function<String,E> si Function<E,String>: adaugate in FileRepository pt serializare si deserializare CSV
 -Supplier / Function: utilizate in RepositoryFactory pentru crearea instantelor de repository fara switch
 -Consumer<T>: utilizat in operatiile terminale forEach(stergeri si afisari)
 -ToIntFunction / IntStream: utilizat la indexarea liniilor corupte din fisier si calculul maximului drumurilor din graf

 4)Referinte la metode:
 -Metoda statica: User::fromCsv, Friendship::fromCsv, UserCriteria::hasComposedName
 -Metoda de instanta a unui obiect anume: System.out::println, friendshipRepository::delete
 -Metoda de instanta a unui obiect oarecare: User::getUsername, Friendship::getId
 -Constructor: ArrayList::new

 5)Bucle pastrate si justificare:
 -Bucla 'while(true)' din consola : pastrata pt executia meniului interactiv
 -Bucla 'while(!queue.isEmpty())' din alg BFS : pastrata ca exploarare clasica pe coada FIFO, rescrierea ei recursiva aducand complexitate nejustificata

 --Laborator 5

 Justificare decizii de proiectare:

 1) Am ales sa continui utilizarea ca cheie primara a username ului, deoarece permite o experienta mai placuta de gestionare a prieteniilor; am adaugat pentru user
 un camp nou id, care primeste id ul de la baza de date si il afiseaza, iar in cazul in care rulam aplicatia in mod FILE, campul este dat ca null de catre constructor
 2) Relatia dintre prietenii este simetrica, de aceea am pous CHECK id1<id2, astfel nu permit inserarea de auto-prietenie si nici duplicate de tipul (1-2) (2-1)
 3) Logica la nivel de BD se face cu id uri numerice, iar in restul aplicatiei ne folosim de functia extractFriendship pentru a adapta la tuplul de tip String,String
 4) Am ales stergerea in cascada deoarece:
 -Integritate garantata atomic la nivel de SGBD
 -Evita multiple interogari DELETE din aplicatie si pastreaza Service ul independent de modul de stocare
 5) Tratarea exceptiilor SQLException: convertite prin translateSqlException(), aplicatia distinge problema in functie de codul 'SQLState', afisand in consola mesaje clare
 de eroare
