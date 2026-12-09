
package utb.fai.soapservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import utb.fai.soapservice.Model.AuthorPersistent;
import utb.fai.soapservice.Model.BookPersistent;
import utb.fai.soapservice.Repository.AuthorRepository;
import utb.fai.soapservice.Repository.BookRepository;

@Service
@Transactional
public class LibraryService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    public AuthorPersistent getAuthor(long authorId) {

        return authorRepository.findById(authorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Author not found"));
    }

    public BookPersistent getBook(long bookId) {

        return bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Book not found"));
    }

    public BookPersistent createBook(BookPersistent book) {

        validateBook(book);

        AuthorPersistent author =
                getAuthor(book.getAuthor().getId());

        book.setId(null);
        book.setAuthor(author);

        return bookRepository.save(book);
    }

    public BookPersistent updateBook(
            long bookId, BookPersistent book) {

        validateBook(book);

        BookPersistent existingBook = getBook(bookId);

        AuthorPersistent author =
                getAuthor(book.getAuthor().getId());

        existingBook.setTitle(book.getTitle());
        existingBook.setAuthor(author);

        return bookRepository.save(existingBook);
    }

    public void deleteBook(long bookId) {

        BookPersistent book = getBook(bookId);

        bookRepository.delete(book);
    }

    public AuthorPersistent createAuthor(
            AuthorPersistent author) {

        validateAuthor(author);

        author.setId(null);

        return authorRepository.save(author);
    }

    public void deleteAuthor(long authorId) {

        AuthorPersistent author = getAuthor(authorId);

        bookRepository.deleteByAuthor_Id(authorId);
        authorRepository.delete(author);
    }

    private void validateAuthor(AuthorPersistent author) {

        if (author == null) {
            throw new IllegalArgumentException("Author is required");
        }

        if (!isSingleWord(author.getName())) {
            throw new IllegalArgumentException("Invalid author name");
        }

        if (!isSingleWord(author.getSurname())) {
            throw new IllegalArgumentException("Invalid author surname");
        }
    }

    private void validateBook(BookPersistent book) {

        if (book == null) {
            throw new IllegalArgumentException("Book is required");
        }

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new IllegalArgumentException("Invalid book title");
        }

        if (book.getAuthor() == null ||
                book.getAuthor().getId() == null) {

            throw new IllegalArgumentException("Author is required");
        }
    }

    private boolean isSingleWord(String value) {

        return value != null
                && !value.isBlank()
                && value.matches("(?U)\\S+");
    }
}
