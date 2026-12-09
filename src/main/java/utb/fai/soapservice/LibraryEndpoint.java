
package utb.fai.soapservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.*;

import utb.fai.soapservice.Model.AuthorPersistent;
import utb.fai.soapservice.Model.BookPersistent;

import com.example.book_web_service.*;

@Endpoint
public class LibraryEndpoint {

    private static final String NAMESPACE_URI =
            "http://example.com/book-web-service";

    @Autowired
    private LibraryService libraryService;

    // GET BOOK

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "getBookRequest")
    @ResponsePayload
    public GetBookResponse getBook(
            @RequestPayload GetBookRequest request) {

        BookPersistent book =
                libraryService.getBook(request.getBookId());

        GetBookResponse response = new GetBookResponse();
        response.setBook(toSoapBook(book));

        return response;
    }

    // CREATE BOOK

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "createBookRequest")
    @ResponsePayload
    public CreateBookResponse createBook(
            @RequestPayload CreateBookRequest request) {

        BookPersistent book =
                toPersistentBook(request.getBook());

        BookPersistent createdBook =
                libraryService.createBook(book);

        CreateBookResponse response = new CreateBookResponse();
        response.setBook(toSoapBook(createdBook));

        return response;
    }

    // UPDATE BOOK

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "updateBookRequest")
    @ResponsePayload
    public UpdateBookResponse updateBook(
            @RequestPayload UpdateBookRequest request) {

        BookPersistent book =
                toPersistentBook(request.getBook());

        BookPersistent updatedBook =
                libraryService.updateBook(
                        request.getBookId(), book);

        UpdateBookResponse response = new UpdateBookResponse();
        response.setBook(toSoapBook(updatedBook));

        return response;
    }

    // DELETE BOOK

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "deleteBookRequest")
    @ResponsePayload
    public DeleteBookResponse deleteBook(
            @RequestPayload DeleteBookRequest request) {

        libraryService.deleteBook(request.getBookId());

        DeleteBookResponse response = new DeleteBookResponse();
        response.setMessage("Book deleted successfully");

        return response;
    }

    // GET AUTHOR

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "getAuthorRequest")
    @ResponsePayload
    public GetAuthorResponse getAuthor(
            @RequestPayload GetAuthorRequest request) {

        AuthorPersistent author =
                libraryService.getAuthor(request.getAuthorId());

        GetAuthorResponse response = new GetAuthorResponse();
        response.setAuthor(toSoapAuthor(author));

        return response;
    }

    // CREATE AUTHOR

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "createAuthorRequest")
    @ResponsePayload
    public CreateAuthorResponse createAuthor(
            @RequestPayload CreateAuthorRequest request) {

        AuthorPersistent author =
                toPersistentAuthor(request.getAuthor());

        AuthorPersistent createdAuthor =
                libraryService.createAuthor(author);

        CreateAuthorResponse response =
                new CreateAuthorResponse();

        response.setAuthor(toSoapAuthor(createdAuthor));

        return response;
    }

    // DELETE AUTHOR

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "deleteAuthorRequest")
    @ResponsePayload
    public DeleteAuthorResponse deleteAuthor(
            @RequestPayload DeleteAuthorRequest request) {

        libraryService.deleteAuthor(request.getAuthorId());

        DeleteAuthorResponse response =
                new DeleteAuthorResponse();

        response.setMessage("Author deleted successfully");

        return response;
    }

    // MAPPING: Persistent -> SOAP

    private Author toSoapAuthor(AuthorPersistent persistent) {

        Author author = new Author();

        author.setId(persistent.getId());
        author.setName(persistent.getName());
        author.setSurname(persistent.getSurname());

        return author;
    }

    private Book toSoapBook(BookPersistent persistent) {

        Book book = new Book();

        book.setId(persistent.getId());
        book.setTitle(persistent.getTitle());
        book.setAuthorID(persistent.getAuthor().getId());

        return book;
    }

    // MAPPING: SOAP -> Persistent

    private AuthorPersistent toPersistentAuthor(Author author) {

        if (author == null) {
            throw new IllegalArgumentException("Author is required");
        }

        AuthorPersistent persistent = new AuthorPersistent();

        persistent.setId(author.getId());
        persistent.setName(author.getName());
        persistent.setSurname(author.getSurname());

        return persistent;
    }

    private BookPersistent toPersistentBook(Book book) {

        if (book == null) {
            throw new IllegalArgumentException("Book is required");
        }

        BookPersistent persistent = new BookPersistent();

        persistent.setId(book.getId());
        persistent.setTitle(book.getTitle());

        AuthorPersistent author = new AuthorPersistent();
        author.setId(book.getAuthorID());

        persistent.setAuthor(author);

        return persistent;
    }
}
