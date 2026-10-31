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